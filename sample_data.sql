USE SmartExpenseTracker;

INSERT INTO Users
(name,email,phone)

VALUES
('Sathvik','sathvik@gmail.com','9876543210');

INSERT INTO Categories(category_name)

VALUES
('Food'),
('Travel'),
('Shopping'),
('Education'),
('Bills');

INSERT INTO Transactions
(user_id,category_id,amount,
transaction_type,date,description)

VALUES

(1,1,500,'Expense',
'2026-05-17','Dinner'),

(1,2,1000,'Expense',
'2026-05-17','Bus Ticket'),

(1,4,3000,'Expense',
'2026-05-17','Books'),

(1,1,10000,'Income',
'2026-05-17','Scholarship');

INSERT INTO Budgets
(user_id,category_id,budget_amount,month_name)

VALUES

(1,1,5000,'May'),
(1,2,3000,'May'),
(1,4,6000,'May');