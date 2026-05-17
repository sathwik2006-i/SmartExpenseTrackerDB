USE SmartExpenseTracker;

DELIMITER //

CREATE TRIGGER check_amount

BEFORE INSERT

ON Transactions

FOR EACH ROW

BEGIN

IF NEW.amount < 0 THEN

SIGNAL SQLSTATE '45000'

SET MESSAGE_TEXT='Amount cannot be negative';

END IF;

END//

DELIMITER ;