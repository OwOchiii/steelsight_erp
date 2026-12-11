#!/usr/bin/env python3
"""
Draws the workflow figures of the SRS (Report 3, section 1.2) as swimlane diagrams.

Each figure is written once below as lanes, nodes and edges. From that one layout the script writes
an editable draw.io file and an SVG, and Microsoft Edge (headless, on Windows) turns the SVG into a PNG
at 200 %. Both land in docs/diagrams/srs-workflows/.

Before anything is written, every figure is checked against the panel's rules:
  * a decision is a Yes/No question: exactly two ways out, labelled Yes and No;
  * there is one Start with nothing coming into it, and every path ends in an End;
  * no line crosses, touches or runs along another line, and no line passes through a box.
A figure that breaks a rule stops the run with the reason.

    python3 scripts/srs_workflow_diagrams.py            # check, write .drawio/.svg and render PNGs
    python3 scripts/srs_workflow_diagrams.py --no-png   # check and write .drawio/.svg only
    python3 scripts/srs_workflow_diagrams.py wf-1-2-6   # only the figures whose file name starts so
"""
from __future__ import annotations

import html
import os
import subprocess
import sys
import tempfile
from dataclasses import dataclass, field
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "docs" / "diagrams" / "srs-workflows"
EDGE = Path("/mnt/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe")

# --- look -------------------------------------------------------------------------------------------
FONT = "Arial, Helvetica, sans-serif"
LANE_HEAD = 36
TOP = 44                      # top of the lanes (title above)
FIRST_ROW = TOP + LANE_HEAD + 50
ROW = 92                      # distance between rows
STEP_W, STEP_H = 160, 52
DEC_W, DEC_H = 150, 66
TERM_W, TERM_H = 110, 40
BAR_H = 8
COLORS = {
    "lane_head": "#DFE6F1", "lane_a": "#F3F6FB", "lane_b": "#FFFFFF", "lane_line": "#777777",
    "step_fill": "#FFFFFF", "step_line": "#2B4472", "term_fill": "#E2F0E3",
    "dec_fill": "#FFF4D3", "dec_line": "#8A6D00", "edge": "#333333", "label": "#A52A2A", "text": "#222222",
}


# --- model ------------------------------------------------------------------------------------------
@dataclass
class Node:
    id: str
    kind: str                 # start, end, step, dec, bar
    label: str
    cx: float
    cy: float
    w: float
    h: float

    @property
    def left(self):
        return self.cx - self.w / 2

    @property
    def right(self):
        return self.cx + self.w / 2

    @property
    def top(self):
        return self.cy - self.h / 2

    @property
    def bottom(self):
        return self.cy + self.h / 2

    def port(self, side: str, frac: float = 0.5):
        """A point on the border: t/b/l/r, frac along that side (0 = left/top end)."""
        if side == "t":
            return (self.left + self.w * frac, self.top)
        if side == "b":
            return (self.left + self.w * frac, self.bottom)
        if side == "l":
            return (self.left, self.top + self.h * frac)
        if side == "r":
            return (self.right, self.top + self.h * frac)
        raise ValueError(side)

    def rel(self, side: str, frac: float):
        return {"t": (frac, 0), "b": (frac, 1), "l": (0, frac), "r": (1, frac)}[side]


@dataclass
class Edge:
    src: str
    dst: str
    label: str | None
    exit: tuple
    entry: tuple
    via: list
    points: list = field(default_factory=list)


class Figure:
    def __init__(self, file: str, title: str, lanes: list, widths: list | None = None, row: float = ROW):
        self.file = file
        self.title = title
        self.lanes = lanes
        self.widths = widths or [240] * len(lanes)
        self.row = row
        self.nodes: dict[str, Node] = {}
        self.edges: list[Edge] = []
        self.x0 = [30.0]
        for w in self.widths:
            self.x0.append(self.x0[-1] + w)

    # placing ---------------------------------------------------------------------------------------
    def x(self, lane: int, dx: float = 0):
        return (self.x0[lane] + self.x0[lane + 1]) / 2 + dx

    def y(self, row: float):
        return FIRST_ROW + row * self.row

    def _add(self, id, kind, label, lane, row, dx, w, h):
        if id in self.nodes:
            raise ValueError(f"{self.file}: node {id} twice")
        self.nodes[id] = Node(id, kind, label, self.x(lane, dx), self.y(row), w, h)
        return id

    def start(self, id, lane, row, dx=0, label="Start"):
        return self._add(id, "start", label, lane, row, dx, TERM_W, TERM_H)

    def end(self, id, lane, row, dx=0, label="End", w=TERM_W):
        return self._add(id, "end", label, lane, row, dx, w, TERM_H if len(label) < 14 else 48)

    def step(self, id, label, lane, row, dx=0, w=STEP_W):
        return self._add(id, "step", label, lane, row, dx, w, STEP_H)

    def dec(self, id, label, lane, row, dx=0, w=DEC_W, h=DEC_H):
        return self._add(id, "dec", label, lane, row, dx, w, h)

    def frac(self, id, x):
        """Where x lies along the width of node id, for a port on its top or bottom."""
        n = self.nodes[id]
        return (x - n.left) / n.w

    def bar(self, id, lane_from, lane_to, row, label=""):
        left, right = self.x(lane_from) - 70, self.x(lane_to) + 70
        self.nodes[id] = Node(id, "bar", label, (left + right) / 2, self.y(row), right - left, BAR_H)
        return id

    def edge(self, src, dst, label=None, exit="b", entry="t", via=None):
        ex = exit if isinstance(exit, tuple) else (exit, 0.5)
        en = entry if isinstance(entry, tuple) else (entry, 0.5)
        self.edges.append(Edge(src, dst, label, ex, en, via or []))

    # routing ---------------------------------------------------------------------------------------
    def route(self):
        for e in self.edges:
            a, b = self.nodes[e.src], self.nodes[e.dst]
            p0, p1 = a.port(*e.exit), b.port(*e.entry)
            pts = [p0]
            if e.via:
                for v in e.via:
                    pts.append(self._resolve(v, pts[-1]))
            else:
                pts += self._auto(p0, e.exit[0], p1, e.entry[0])
            pts.append(p1)
            e.points = _simplify(pts)

    @staticmethod
    def _resolve(v, prev):
        # ("x", 120) keeps y of the previous point, ("y", 300) keeps x; a tuple (x, y) is absolute
        if v[0] == "x":
            return (v[1], prev[1])
        if v[0] == "y":
            return (prev[0], v[1])
        return v

    @staticmethod
    def _auto(p0, s0, p1, s1):
        (x0, y0), (x1, y1) = p0, p1
        vertical0 = s0 in "tb"
        vertical1 = s1 in "tb"
        if vertical0 and vertical1:
            if abs(x0 - x1) < 0.5:
                return []
            mid = (y0 + y1) / 2
            return [(x0, mid), (x1, mid)]
        if not vertical0 and not vertical1:
            if abs(y0 - y1) < 0.5:
                return []
            mid = (x0 + x1) / 2
            return [(mid, y0), (mid, y1)]
        if not vertical0 and vertical1:
            return [(x1, y0)]
        return [(x0, y1)]

    # checks ----------------------------------------------------------------------------------------
    def check(self):
        errors = []
        outs = {n: [] for n in self.nodes}
        ins = {n: [] for n in self.nodes}
        for e in self.edges:
            outs[e.src].append(e)
            ins[e.dst].append(e)
        starts = [n for n in self.nodes.values() if n.kind == "start"]
        if len(starts) != 1:
            errors.append(f"needs exactly one Start, has {len(starts)}")
        for n in self.nodes.values():
            if n.kind == "start" and ins[n.id]:
                errors.append(f"Start {n.id} has a line coming in")
            if n.kind == "end" and outs[n.id]:
                errors.append(f"End {n.id} has a line going out")
            if n.kind != "end" and not outs[n.id]:
                errors.append(f"{n.id} ({n.label}) leads nowhere: it needs a line to the next step or an End")
            if n.kind != "start" and not ins[n.id]:
                errors.append(f"{n.id} ({n.label}) is never reached")
            if n.kind == "dec":
                labels = sorted((e.label or "") for e in outs[n.id])
                if labels != ["No", "Yes"]:
                    errors.append(f"decision {n.id} ({n.label}) needs exactly a Yes and a No way out, has {labels}")
            elif n.kind != "dec":
                for e in outs[n.id]:
                    if e.label:
                        errors.append(f"only a decision labels its lines ({n.id} -> {e.dst}: {e.label})")
            if n.top < TOP + LANE_HEAD + 6:
                errors.append(f"{n.id} overlaps the lane titles")
        # every node reachable from Start, and an End reachable from every node
        if len(starts) == 1:
            seen, todo = set(), [starts[0].id]
            while todo:
                k = todo.pop()
                if k in seen:
                    continue
                seen.add(k)
                todo += [e.dst for e in outs[k]]
            for n in self.nodes:
                if n not in seen:
                    errors.append(f"{n} cannot be reached from Start")
        ends = {n for n, v in self.nodes.items() if v.kind == "end"}
        good, changed = set(ends), True
        while changed:
            changed = False
            for e in self.edges:
                if e.dst in good and e.src not in good:
                    good.add(e.src)
                    changed = True
        for n in self.nodes:
            if n not in good:
                errors.append(f"{n} has no path to an End")
        # boxes must not overlap
        vals = list(self.nodes.values())
        for i, a in enumerate(vals):
            for b in vals[i + 1:]:
                if a.left < b.right + 8 and b.left < a.right + 8 and a.top < b.bottom + 8 and b.top < a.bottom + 8:
                    errors.append(f"boxes {a.id} and {b.id} overlap")
        # lines: orthogonal, not through boxes, never touching each other
        for e in self.edges:
            if e.label:
                lx, ly, anchor = _label_pos(e)
                w = 7 * len(e.label)
                left = lx if anchor == "start" else lx - w
                box = Node("label", "label", e.label, left + w / 2, ly - 4, w, 12)
                for n in self.nodes.values():
                    if _seg_hits_box((box.left, box.top), (box.right, box.bottom), n, pad=2):
                        errors.append(f"label {e.label!r} of {e.src}->{e.dst} overlaps {n.id} ({n.label})")
        segs = []
        for k, e in enumerate(self.edges):
            for i in range(len(e.points) - 1):
                p, q = e.points[i], e.points[i + 1]
                if abs(p[0] - q[0]) > 0.5 and abs(p[1] - q[1]) > 0.5:
                    errors.append(f"line {e.src}->{e.dst} has a slanted part {p}->{q}")
                segs.append((k, i, p, q))
                for n in self.nodes.values():
                    first, last = i == 0, i == len(e.points) - 2
                    if (n.id == e.src and first) or (n.id == e.dst and last):
                        continue
                    if _seg_hits_box(p, q, n, pad=0 if n.id in (e.src, e.dst) else 4):
                        errors.append(f"line {e.src}->{e.dst} passes through {n.id} ({n.label})")
        for i, (k1, s1, p1, q1) in enumerate(segs):
            for (k2, s2, p2, q2) in segs[i + 1:]:
                if k1 == k2:
                    continue
                if _segs_touch(p1, q1, p2, q2):
                    e1, e2 = self.edges[k1], self.edges[k2]
                    errors.append(f"lines {e1.src}->{e1.dst} and {e2.src}->{e2.dst} cross or touch near {p1}/{p2}")
        if errors:
            raise SystemExit(f"{self.file}: " + "\n  ".join(["breaks the diagram rules:"] + errors))

    # size ------------------------------------------------------------------------------------------
    def size(self):
        bottom = max(max(n.bottom for n in self.nodes.values()),
                     max(p[1] for e in self.edges for p in e.points)) + 40
        return self.x0[-1] + 30, bottom + 10, bottom

    # output ----------------------------------------------------------------------------------------
    def svg(self) -> str:
        width, height, lane_bottom = self.size()
        o = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{width:.0f}" height="{height:.0f}" '
             f'viewBox="0 0 {width:.0f} {height:.0f}" font-family="{FONT}">',
             f'<defs><marker id="arrow-{self.file}" viewBox="0 0 10 10" refX="10" refY="5" markerWidth="7" markerHeight="7" '
             f'orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="{COLORS["edge"]}"/></marker></defs>',
             f'<rect width="100%" height="100%" fill="#FFFFFF"/>',
             f'<text x="20" y="28" font-size="15" font-weight="bold" fill="#111">{_esc(self.title)}</text>']
        for i, name in enumerate(self.lanes):
            x, w = self.x0[i], self.widths[i]
            fill = COLORS["lane_a"] if i % 2 == 0 else COLORS["lane_b"]
            o.append(f'<rect x="{x}" y="{TOP}" width="{w}" height="{lane_bottom - TOP}" fill="{fill}" '
                     f'stroke="{COLORS["lane_line"]}" stroke-width="1"/>')
            o.append(f'<rect x="{x}" y="{TOP}" width="{w}" height="{LANE_HEAD}" fill="{COLORS["lane_head"]}" '
                     f'stroke="{COLORS["lane_line"]}" stroke-width="1"/>')
            o.append(_text_block(name, x + w / 2, TOP + LANE_HEAD / 2, 12, bold=True, width=w - 10))
        for e in self.edges:
            d = " ".join(f"{'M' if i == 0 else 'L'}{p[0]:.1f},{p[1]:.1f}" for i, p in enumerate(e.points))
            o.append(f'<path d="{d}" fill="none" stroke="{COLORS["edge"]}" stroke-width="1.3" marker-end="url(#arrow-{self.file})"/>')
        for n in self.nodes.values():
            o.append(_node_svg(n))
        for e in self.edges:
            if e.label:
                lx, ly, anchor = _label_pos(e)
                o.append(f'<text x="{lx:.1f}" y="{ly:.1f}" font-size="11" font-weight="bold" text-anchor="{anchor}" '
                         f'fill="{COLORS["label"]}">{_esc(e.label)}</text>')
        o.append("</svg>")
        return "\n".join(o)

    def drawio(self) -> str:
        width, height, lane_bottom = self.size()
        cells = ['<mxCell id="0"/>', '<mxCell id="1" parent="0"/>',
                 f'<mxCell id="title" value="{_attr(self.title)}" style="text;html=1;fontSize=15;fontStyle=1;align=left;'
                 f'verticalAlign=middle;" vertex="1" parent="1"><mxGeometry x="20" y="14" width="760" height="24" '
                 f'as="geometry"/></mxCell>']
        for i, name in enumerate(self.lanes):
            fill = COLORS["lane_a"] if i % 2 == 0 else COLORS["lane_b"]
            cells.append(
                f'<mxCell id="lane{i}" value="{_attr(name)}" style="swimlane;html=1;startSize={LANE_HEAD};'
                f'fillColor={COLORS["lane_head"]};swimlaneFillColor={fill};strokeColor={COLORS["lane_line"]};'
                f'fontStyle=1;fontSize=12;fontColor={COLORS["text"]};collapsible=0;" vertex="1" parent="1">'
                f'<mxGeometry x="{self.x0[i]}" y="{TOP}" width="{self.widths[i]}" height="{lane_bottom - TOP}" '
                f'as="geometry"/></mxCell>')
        for n in self.nodes.values():
            cells.append(f'<mxCell id="{n.id}" value="{_attr(n.label)}" style="{_drawio_style(n)}" vertex="1" '
                         f'parent="1"><mxGeometry x="{n.left:.1f}" y="{n.top:.1f}" width="{n.w:.1f}" height="{n.h:.1f}" '
                         f'as="geometry"/></mxCell>')
        for k, e in enumerate(self.edges):
            a, b = self.nodes[e.src], self.nodes[e.dst]
            ex, ey = a.rel(*e.exit)
            nx, ny = b.rel(*e.entry)
            style = (f"edgeStyle=orthogonalEdgeStyle;rounded=0;html=1;endArrow=block;endFill=1;"
                     f"strokeColor={COLORS['edge']};strokeWidth=1.3;exitX={ex};exitY={ey};exitDx=0;exitDy=0;"
                     f"entryX={nx};entryY={ny};entryDx=0;entryDy=0;fontColor={COLORS['label']};fontStyle=1;"
                     f"fontSize=11;labelBackgroundColor=#FFFFFF;")
            pts = "".join(f'<mxPoint x="{p[0]:.1f}" y="{p[1]:.1f}"/>' for p in e.points[1:-1])
            cells.append(f'<mxCell id="e{k}" value="{_attr(e.label or "")}" style="{style}" edge="1" parent="1" '
                         f'source="{e.src}" target="{e.dst}"><mxGeometry x="-0.6" relative="1" as="geometry">'
                         f'<Array as="points">{pts}</Array></mxGeometry></mxCell>')
        return (f'<mxfile host="Electron" type="device"><diagram name="{_attr(self.title)}" id="{self.file}">'
                f'<mxGraphModel dx="{width:.0f}" dy="{height:.0f}" grid="1" gridSize="10" guides="1" tooltips="1" '
                f'connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="{width:.0f}" '
                f'pageHeight="{height:.0f}" math="0" shadow="0"><root>{"".join(cells)}</root></mxGraphModel>'
                f'</diagram></mxfile>\n')


# --- geometry helpers --------------------------------------------------------------------------------
def _simplify(pts):
    out = []
    for p in pts:
        p = (round(p[0], 1), round(p[1], 1))
        if out and abs(out[-1][0] - p[0]) < 0.5 and abs(out[-1][1] - p[1]) < 0.5:
            continue
        out.append(p)
    # drop middle points that lie on a straight line
    i = 1
    while i < len(out) - 1:
        a, b, c = out[i - 1], out[i], out[i + 1]
        if (abs(a[0] - b[0]) < 0.5 and abs(b[0] - c[0]) < 0.5) or (abs(a[1] - b[1]) < 0.5 and abs(b[1] - c[1]) < 0.5):
            out.pop(i)
        else:
            i += 1
    return out


def _seg_hits_box(p, q, n, pad):
    x1, x2 = sorted((p[0], q[0]))
    y1, y2 = sorted((p[1], q[1]))
    return x1 < n.right + pad and x2 > n.left - pad and y1 < n.bottom + pad and y2 > n.top - pad


def _segs_touch(p1, q1, p2, q2, gap=3):
    ax1, ax2 = sorted((p1[0], q1[0]))
    ay1, ay2 = sorted((p1[1], q1[1]))
    bx1, bx2 = sorted((p2[0], q2[0]))
    by1, by2 = sorted((p2[1], q2[1]))
    return ax1 <= bx2 + gap and bx1 <= ax2 + gap and ay1 <= by2 + gap and by1 <= ay2 + gap


def _label_pos(e):
    (x0, y0), (x1, y1) = e.points[0], e.points[1]
    if abs(x0 - x1) < 0.5:              # leaves downwards or upwards
        down = y1 > y0
        return x0 + 7, y0 + (16 if down else -8), "start"
    right = x1 > x0
    return x0 + (8 if right else -8), y0 - 6, "start" if right else "end"


# --- drawing helpers ---------------------------------------------------------------------------------
def _esc(t):
    return html.escape(t, quote=False)


def _attr(t):
    return html.escape(t, quote=True)


def _wrap(text, width, size):
    per_line = max(6, int(width / (size * 0.5)))
    lines, cur = [], ""
    for word in text.split():
        if cur and len(cur) + 1 + len(word) > per_line:
            lines.append(cur)
            cur = word
        else:
            cur = f"{cur} {word}".strip()
    if cur:
        lines.append(cur)
    return lines


def _text_block(text, cx, cy, size, bold=False, width=150):
    lines = _wrap(text, width, size)
    lh = size * 1.25
    y = cy - lh * (len(lines) - 1) / 2 + size * 0.35
    weight = ' font-weight="bold"' if bold else ""
    spans = "".join(f'<tspan x="{cx:.1f}" y="{y + i * lh:.1f}">{_esc(line)}</tspan>' for i, line in enumerate(lines))
    return f'<text font-size="{size}" text-anchor="middle" fill="{COLORS["text"]}"{weight}>{spans}</text>'


def _node_svg(n):
    c = COLORS
    if n.kind in ("start", "end"):
        shape = (f'<rect x="{n.left:.1f}" y="{n.top:.1f}" width="{n.w}" height="{n.h}" rx="{n.h / 2}" '
                 f'fill="{c["term_fill"]}" stroke="{c["step_line"]}" stroke-width="1.4"/>')
        return shape + _text_block(n.label, n.cx, n.cy, 12, width=n.w - 14)
    if n.kind == "step":
        shape = (f'<rect x="{n.left:.1f}" y="{n.top:.1f}" width="{n.w}" height="{n.h}" rx="5" '
                 f'fill="{c["step_fill"]}" stroke="{c["step_line"]}" stroke-width="1.4"/>')
        return shape + _text_block(n.label, n.cx, n.cy, 12, width=n.w - 12)
    if n.kind == "dec":
        pts = f"{n.cx},{n.top} {n.right},{n.cy} {n.cx},{n.bottom} {n.left},{n.cy}"
        shape = f'<polygon points="{pts}" fill="{c["dec_fill"]}" stroke="{c["dec_line"]}" stroke-width="1.4"/>'
        return shape + _text_block(n.label, n.cx, n.cy, 11, width=n.w * 0.66)
    if n.kind == "bar":
        return f'<rect x="{n.left:.1f}" y="{n.top:.1f}" width="{n.w}" height="{n.h}" fill="#333333"/>'
    raise ValueError(n.kind)


def _drawio_style(n):
    c = COLORS
    if n.kind in ("start", "end"):
        return (f"rounded=1;arcSize=50;fillColor={c['term_fill']};strokeColor={c['step_line']};html=1;whiteSpace=wrap;"
                f"fontSize=12;fontColor={c['text']};strokeWidth=1.4;")
    if n.kind == "step":
        return (f"rounded=1;arcSize=10;fillColor={c['step_fill']};strokeColor={c['step_line']};html=1;whiteSpace=wrap;"
                f"fontSize=12;fontColor={c['text']};strokeWidth=1.4;")
    if n.kind == "dec":
        return (f"rhombus;fillColor={c['dec_fill']};strokeColor={c['dec_line']};html=1;whiteSpace=wrap;fontSize=11;"
                f"fontColor={c['text']};strokeWidth=1.4;")
    return "line;strokeWidth=8;fillColor=none;strokeColor=#333333;html=1;"


# --- rendering ----------------------------------------------------------------------------------------
def render_png(fig: Figure, svg: str, png: Path):
    width, height, _ = fig.size()
    page = (f'<!doctype html><html><head><meta charset="utf-8"><style>html,body{{margin:0;padding:0;background:#fff}}'
            f'svg{{display:block}}</style></head><body>{svg}</body></html>')
    work = ROOT / "target" / "diagram-render"
    work.mkdir(parents=True, exist_ok=True)
    page_file = work / f"{fig.file}.html"
    page_file.write_text(page, encoding="utf-8")
    shot = work / f"{fig.file}.png"
    if shot.exists():
        shot.unlink()
    win = lambda p: subprocess.run(["wslpath", "-w", str(p)], capture_output=True, text=True, check=True).stdout.strip()
    with tempfile.TemporaryDirectory(dir=work) as profile:
        subprocess.run([str(EDGE), "--headless=new", "--disable-gpu", "--hide-scrollbars", "--no-first-run",
                        f"--user-data-dir={win(profile)}", "--force-device-scale-factor=2",
                        f"--window-size={int(width)},{int(height)}", f"--screenshot={win(shot)}",
                        "file:///" + win(page_file).replace("\\", "/")],
                       check=True, capture_output=True, timeout=120)
    if not shot.exists():
        raise SystemExit(f"{fig.file}: Edge wrote no screenshot")
    png.write_bytes(shot.read_bytes())


# ======================================================================================================
# The figures. Step numbers and names match the step tables in the SRS (6) DRAFT.
# ======================================================================================================
def figures() -> list[Figure]:
    from srs_workflow_figures import ALL
    return [make() for make in ALL]


def main(argv):
    want_png = "--no-png" not in argv
    only = [a for a in argv if not a.startswith("--")]
    sys.path.insert(0, str(Path(__file__).resolve().parent))
    OUT.mkdir(parents=True, exist_ok=True)
    done = []
    for fig in figures():
        if only and not any(fig.file.startswith(o) for o in only):
            continue
        fig.route()
        fig.check()
        (OUT / f"{fig.file}.drawio").write_text(fig.drawio(), encoding="utf-8")
        svg = fig.svg()
        (OUT / f"{fig.file}.svg").write_text(svg, encoding="utf-8")
        if want_png:
            render_png(fig, svg, OUT / f"{fig.file}.png")
        done.append(fig.file)
    print("checked and written:", ", ".join(done))


if __name__ == "__main__":
    main(sys.argv[1:])
