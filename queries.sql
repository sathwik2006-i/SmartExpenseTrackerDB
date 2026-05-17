USE SmartExpenseTracker;

-- Display all transactions

SELECT * FROM Transactions;


-- JOIN Query

SELECT

u.name,
c.category_name,
t.amount,
t.transaction_type,
t.date,
t.description

FROM Transactions t

JOIN Users u
ON t.user_id=u.user_id

JOIN Categories c
ON t.category_id=c.category_id;


-- Total Expense

SELECT
SUM(amount) AS TotalExpense

FROM Transactions

WHERE transaction_type='Expense';


-- Total Income

SELECT
SUM(amount) AS TotalIncome

FROM Transactions

WHERE transaction_type='Income';


-- Current Balance

SELECT

SUM(

CASE

WHEN transaction_type='Income'

THEN amount

ELSE -amount

END

) AS Balance

FROM Transactions;


-- Category wise expense

SELECT

c.category_name,
SUM(t.amount) AS TotalSpent

FROM Transactions t

JOIN Categories c

ON t.category_id=c.category_id

WHERE t.transaction_type='Expense'

GROUP BY c.category_name;


-- Highest spending category

SELECT

c.category_name,
SUM(t.amount) AS TotalSpent

FROM Transactions t

JOIN Categories c

ON t.category_id=c.category_id

WHERE t.transaction_type='Expense'

GROUP BY c.category_name

ORDER BY TotalSpent DESC

LIMIT 1;