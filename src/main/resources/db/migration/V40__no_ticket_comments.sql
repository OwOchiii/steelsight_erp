-- Decided on 16/12/2026: tickets have no comments, Take or Assign any more, because one Admin handles every
-- ticket (BR-61). The team leader of the creator reads the ticket only. The HSE Officer the Admin asks about
-- a PPE appeal writes the facts on it. Old comments stay in ticket_comment; nothing reads or adds them now.
DROP FUNCTION can_comment_ticket(bigint, bigint);

UPDATE permission SET description = 'See the tickets opened by the team I lead' WHERE code = 'TICKET_READ_TEAM';
UPDATE permission SET description = 'Ask for facts and decide any ticket' WHERE code = 'TICKET_UPDATE_ALL';
UPDATE permission SET description = 'Ask for facts and decide tickets in my role''s categories' WHERE code = 'TICKET_UPDATE_HANDLED';
