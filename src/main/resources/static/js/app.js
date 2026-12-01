// Runs before the page paints, so a dark-mode user never sees a flash of the light theme.
(function () {
    var saved = null;
    try { saved = localStorage.getItem('steelsight-theme'); } catch (e) { /* storage can be blocked */ }
    var dark = saved ? saved === 'dark' : window.matchMedia('(prefers-color-scheme: dark)').matches;
    document.documentElement.setAttribute('data-theme', dark ? 'dark' : 'light');
})();

// Listeners sit on the document, so they keep working after htmx swaps the page body.
document.addEventListener('click', function (event) {
    // A button with data-dialog-open="<id>" opens that <dialog>; data-dialog-close closes its own.
    var opener = event.target.closest('[data-dialog-open]');
    if (opener) {
        var dialog = document.getElementById(opener.getAttribute('data-dialog-open'));
        if (dialog && dialog.showModal) {
            dialog.showModal();
        }
        return;
    }
    var closer = event.target.closest('[data-dialog-close]');
    if (closer && closer.closest('dialog')) {
        closer.closest('dialog').close();
        return;
    }
    var root = document.documentElement;

    if (event.target.closest('[data-theme-toggle]')) {
        var next = root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
        root.setAttribute('data-theme', next);
        try { localStorage.setItem('steelsight-theme', next); } catch (e) { /* the choice lasts this page only */ }
    }

    if (event.target.closest('[data-nav-toggle]')) {
        root.toggleAttribute('data-nav-open');
    }

    // A click anywhere else closes an open menu.
    document.querySelectorAll('details.menu[open]').forEach(function (menu) {
        if (!menu.contains(event.target)) {
            menu.removeAttribute('open');
        }
    });
});

document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape') {
        document.documentElement.removeAttribute('data-nav-open');
    }
});

// A photo over the limit is flagged as soon as it's chosen, so nobody waits for an upload that will be refused.
// The browser then won't send the form and shows the message next to the field. The server checks again.
document.addEventListener('change', function (event) {
    var input = event.target;
    if (!input.matches || !input.matches('input[type="file"][data-max-bytes]')) {
        return;
    }
    var max = Number(input.getAttribute('data-max-bytes'));
    var tooLarge = Array.prototype.some.call(input.files || [], function (file) { return file.size > max; });
    input.setCustomValidity(tooLarge ? input.getAttribute('data-too-large') || 'Too large' : '');
    if (tooLarge) {
        input.reportValidity();
    }
});

// On a leave request, picking another shift refills the times the way the server does (LeaveTimes):
// a future shift is taken off whole, today's shift is left from now until its end.
document.addEventListener('change', function (event) {
    var select = event.target;
    if (select.id !== 'shiftId' || !select.form) {
        return;
    }
    var category = select.form.querySelector('#categoryId');
    var chosen = category && category.selectedOptions[0];
    var shift = select.selectedOptions[0];
    var from = select.form.querySelector('#leaveFrom');
    var to = select.form.querySelector('#leaveTo');
    if (!chosen || chosen.getAttribute('data-code') !== 'LEAVE' || !shift || !shift.getAttribute('data-end') || !from || !to) {
        return;
    }
    var now = new Date();
    var upcoming = now < new Date(shift.getAttribute('data-starts-at'));
    // "Now" on the site's clock, not the browser's: the shift times are site times
    var siteNow = new Intl.DateTimeFormat('en-GB', { timeZone: select.getAttribute('data-site-zone') || undefined,
        hour: '2-digit', minute: '2-digit', hourCycle: 'h23' }).format(now);
    from.value = upcoming ? shift.getAttribute('data-start') : siteNow;
    to.value = shift.getAttribute('data-end');
});

// Face photo from a webcam (fragments/face-capture.html). The shot goes into the form's own file input, so
// the form posts it exactly like an uploaded file and the server checks it the same way. One camera at a time.
var faceCapture = (function () {
    var live = null;   // { root, stream }
    var request = 0;   // the camera request that may still attach; stop() and each start() move it on
    var session = 0;   // the capture that may still finish; a new start or mode change moves it on
    var MAX_BYTES = 5242880;

    function parts(root) {
        return {
            file: root.querySelector('input[type="file"]'),
            select: root.querySelector('[data-camera]'),
            video: root.querySelector('[data-video]'),
            shot: root.querySelector('[data-shot]'),
            stage: root.querySelector('.webcam-stage'),
            take: root.querySelector('[data-capture]'),
            retake: root.querySelector('[data-retake]'),
            status: root.querySelector('[data-status]')
        };
    }

    function say(root, key, args, error) {
        var text = key ? root.getAttribute('data-msg-' + key) || '' : '';
        (args || []).forEach(function (value, i) { text = text.replace('{' + i + '}', value); });
        var status = parts(root).status;
        status.textContent = text;
        status.classList.toggle('is-error', !!error);
    }

    function stop() {
        request++;
        if (!live) {
            return;
        }
        live.stream.getTracks().forEach(function (track) { track.stop(); });
        var p = parts(live.root);
        p.video.srcObject = null;
        p.stage.classList.remove('is-live');
        p.take.disabled = true;
        live = null;
    }

    function clearShot(root) {
        var p = parts(root);
        p.file.value = '';
        p.shot.hidden = true;
        p.video.hidden = false;
        p.stage.classList.remove('has-shot');
        p.take.hidden = false;
        p.retake.hidden = true;
    }

    function failed(root, error, deviceId) {
        var name = error && error.name;
        if (name === 'OverconstrainedError' && deviceId) {
            start(root, null); // the remembered camera is gone: use any camera
            return;
        }
        var key = name === 'NotAllowedError' || name === 'SecurityError' ? 'denied'
            : name === 'NotFoundError' || name === 'OverconstrainedError' ? 'missing' : 'failed';
        say(root, key, null, true);
    }

    function start(root, deviceId) {
        stop();
        session++;
        var mine = ++request;
        var p = parts(root);
        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            say(root, 'insecure', null, true);
            return;
        }
        say(root, '');
        var video = { width: { ideal: 1280 }, height: { ideal: 720 } };
        if (deviceId) {
            video.deviceId = { exact: deviceId };
        }
        navigator.mediaDevices.getUserMedia({ video: video, audio: false }).then(function (stream) {
            if (mine !== request || root.getAttribute('data-mode') !== 'webcam' || !document.contains(root)) {
                stream.getTracks().forEach(function (track) { track.stop(); });
                return;
            }
            stop();
            live = { root: root, stream: stream };
            p.video.srcObject = stream;
            p.video.onloadedmetadata = function () {
                p.stage.style.aspectRatio = p.video.videoWidth + ' / ' + p.video.videoHeight;
            };
            p.video.play().catch(function () { /* autoplay is allowed for a muted stream */ });
            p.stage.classList.add('is-live');
            p.take.disabled = false;
            var current = stream.getVideoTracks()[0].getSettings().deviceId || '';
            try { localStorage.setItem('steelsight-webcam', current); } catch (e) { /* only a convenience */ }
            return navigator.mediaDevices.enumerateDevices().then(function (devices) {
                var cameras = devices.filter(function (d) { return d.kind === 'videoinput'; });
                p.select.innerHTML = '';
                cameras.forEach(function (d, i) {
                    var label = d.label || (root.getAttribute('data-msg-camera') || 'Camera {0}').replace('{0}', i + 1);
                    p.select.add(new Option(label, d.deviceId, false, d.deviceId === current));
                });
                p.select.disabled = cameras.length < 2;
            });
        }).catch(function (error) {
            if (mine === request) {
                failed(root, error, deviceId);
            }
        });
    }

    function capture(root) {
        var p = parts(root);
        var w = p.video.videoWidth;
        var h = p.video.videoHeight;
        if (!w || !h) {
            return;
        }
        if (w < 480 || h < 480) {
            say(root, 'small', [w, h], true);
            return;
        }
        p.shot.width = w;
        p.shot.height = h;
        p.shot.getContext('2d').drawImage(p.video, 0, 0, w, h);
        var mine = session;
        p.shot.toBlob(function (blob) {
            if (mine !== session || root.getAttribute('data-mode') !== 'webcam' || !document.contains(root)) {
                return; // the person switched mode, camera or page meanwhile
            }
            if (blob && blob.size > MAX_BYTES) {
                say(root, 'large', null, true);
                return;
            }
            if (!blob) {
                say(root, 'failed', null, true);
                return;
            }
            var transfer = new DataTransfer();
            transfer.items.add(new File([blob], 'webcam-' + Date.now() + '.jpg', { type: 'image/jpeg' }));
            p.file.files = transfer.files;
            p.file.dispatchEvent(new Event('change', { bubbles: true })); // runs the size check above
            p.shot.hidden = false;
            p.video.hidden = true;
            p.stage.classList.add('has-shot');
            p.take.hidden = true;
            p.retake.hidden = false;
            stop();
            say(root, 'taken', [w, h]);
        }, 'image/jpeg', 0.92);
    }

    function choose(root, mode) {
        var p = parts(root);
        root.setAttribute('data-mode', mode);
        session++;
        root.querySelectorAll('[data-source]').forEach(function (button) {
            button.setAttribute('aria-pressed', String(button.getAttribute('data-source') === mode));
        });
        root.querySelector('[data-pane="file"]').hidden = mode !== 'file';
        root.querySelector('[data-pane="webcam"]').hidden = mode !== 'webcam';
        clearShot(root);
        // A hidden required input would block the form without a message; the submit check below takes over.
        p.file.required = mode === 'file';
        if (mode === 'webcam') {
            var saved = null;
            try { saved = localStorage.getItem('steelsight-webcam'); } catch (e) { /* only a convenience */ }
            start(root, saved);
        } else {
            if (live && live.root === root) {
                stop();
            }
            say(root, '');
        }
    }

    document.addEventListener('click', function (event) {
        var root = event.target.closest('[data-face-capture]');
        if (!root) {
            return;
        }
        var source = event.target.closest('[data-source]');
        if (source) {
            choose(root, source.getAttribute('data-source'));
        } else if (event.target.closest('[data-capture]')) {
            capture(root);
        } else if (event.target.closest('[data-retake]')) {
            clearShot(root);
            start(root, parts(root).select.value || null);
        }
    });

    document.addEventListener('change', function (event) {
        if (event.target.matches && event.target.matches('[data-face-capture] [data-camera]')) {
            var root = event.target.closest('[data-face-capture]');
            clearShot(root);
            start(root, event.target.value);
        }
    });

    // Webcam chosen but no photo taken: say so instead of sending an empty form.
    document.addEventListener('submit', function (event) {
        var root = event.target.querySelector('[data-face-capture][data-mode="webcam"]');
        if (root && !(parts(root).file.files || []).length) {
            event.preventDefault();
            event.stopImmediatePropagation();
            say(root, 'takeFirst', null, true);
        }
    }, true);

    window.addEventListener('pagehide', stop);
    return { stop: stop };
})();

document.addEventListener('htmx:beforeSwap', function () {
    document.documentElement.removeAttribute('data-nav-open');
    faceCapture.stop();
});
