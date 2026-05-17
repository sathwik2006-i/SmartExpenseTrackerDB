USE SmartExpenseTracker;

DELIMITER //

CREATE PROCEDURE MonthlyExpense()

BEGIN

SELECT

SUM(amount) AS TotalExpense

FROM Transactions

WHERE transaction_type='Expense';

END//

DELIMITER ;


CALL MonthlyExpense();