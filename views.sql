USE SmartExpenseTracker;

CREATE VIEW ExpenseSummary AS

SELECT

u.name,
c.category_name,
SUM(t.amount) AS TotalExpense

FROM Transactions t

JOIN Users u
ON t.user_id=u.user_id

JOIN Categories c
ON t.category_id=c.category_id

WHERE t.transaction_type='Expense'

GROUP BY u.name,c.category_name;