package com.salarytracker.pro.domain.model

import com.salarytracker.pro.data.db.entities.*

fun SalaryEntity.toDomain() = Salary(
    id = id, companyName = companyName, amount = amount,
    salaryDate = salaryDate, bonus = bonus, incentives = incentives,
    deductions = deductions, notes = notes, incomeType = incomeType,
    createdAt = createdAt
)

fun Salary.toEntity() = SalaryEntity(
    id = id, companyName = companyName, amount = amount,
    salaryDate = salaryDate, bonus = bonus, incentives = incentives,
    deductions = deductions, notes = notes, incomeType = incomeType,
    createdAt = createdAt, updatedAt = System.currentTimeMillis()
)

fun ExpenseEntity.toDomain() = Expense(
    id = id, title = title, amount = amount, category = category,
    date = date, notes = notes, isRecurring = isRecurring, createdAt = createdAt
)

fun Expense.toEntity() = ExpenseEntity(
    id = id, title = title, amount = amount, category = category,
    date = date, notes = notes, isRecurring = isRecurring,
    createdAt = createdAt, updatedAt = System.currentTimeMillis()
)

fun SavingsGoalEntity.toDomain() = SavingsGoal(
    id = id, name = name, goalAmount = goalAmount, currentAmount = currentAmount,
    deadline = deadline, notes = notes, isCompleted = isCompleted, createdAt = createdAt
)

fun SavingsGoal.toEntity() = SavingsGoalEntity(
    id = id, name = name, goalAmount = goalAmount, currentAmount = currentAmount,
    deadline = deadline, notes = notes, isCompleted = isCompleted,
    createdAt = createdAt, updatedAt = System.currentTimeMillis()
)

fun LoanEntity.toDomain() = Loan(
    id = id, name = name, loanType = loanType, principalAmount = principalAmount,
    interestRate = interestRate, emiAmount = emiAmount, dueDate = dueDate,
    startDate = startDate, endDate = endDate, remainingBalance = remainingBalance,
    lenderName = lenderName, notes = notes, isActive = isActive, createdAt = createdAt
)

fun Loan.toEntity() = LoanEntity(
    id = id, name = name, loanType = loanType, principalAmount = principalAmount,
    interestRate = interestRate, emiAmount = emiAmount, dueDate = dueDate,
    startDate = startDate, endDate = endDate, remainingBalance = remainingBalance,
    lenderName = lenderName, notes = notes, isActive = isActive,
    createdAt = createdAt, updatedAt = System.currentTimeMillis()
)

fun InvestmentEntity.toDomain() = Investment(
    id = id, name = name, investmentType = investmentType, amountInvested = amountInvested,
    currentValue = currentValue, purchaseDate = purchaseDate, notes = notes,
    isSIP = isSIP, sipAmount = sipAmount, createdAt = createdAt
)

fun Investment.toEntity() = InvestmentEntity(
    id = id, name = name, investmentType = investmentType, amountInvested = amountInvested,
    currentValue = currentValue, purchaseDate = purchaseDate, notes = notes,
    isSIP = isSIP, sipAmount = sipAmount,
    createdAt = createdAt, updatedAt = System.currentTimeMillis()
)

fun BudgetEntity.toDomain(spentAmount: Double = 0.0) = Budget(
    id = id, category = category, budgetAmount = budgetAmount,
    month = month, year = year, spentAmount = spentAmount
)

fun Budget.toEntity() = BudgetEntity(
    id = id, category = category, budgetAmount = budgetAmount,
    month = month, year = year,
    createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis()
)

// ─── Bank Transaction mappers ─────────────────────────────────────────────────

fun com.salarytracker.pro.data.db.entities.BankTransactionEntity.toDomain() = BankTransaction(
    id = id,
    transactionDate = transactionDate,
    description = description,
    debitAmount = debitAmount,
    creditAmount = creditAmount,
    balance = balance,
    category = category,
    isSalary = isSalary,
    isManualCategory = isManualCategory,
    deduplicationHash = deduplicationHash,
    sourcePdfName = sourcePdfName,
    salaryCycleId = salaryCycleId,
    createdAt = createdAt
)

fun BankTransaction.toEntity() = com.salarytracker.pro.data.db.entities.BankTransactionEntity(
    id = id,
    transactionDate = transactionDate,
    description = description,
    debitAmount = debitAmount,
    creditAmount = creditAmount,
    balance = balance,
    category = category,
    isSalary = isSalary,
    isManualCategory = isManualCategory,
    deduplicationHash = deduplicationHash,
    sourcePdfName = sourcePdfName,
    salaryCycleId = salaryCycleId,
    createdAt = createdAt,
    updatedAt = System.currentTimeMillis()
)

// ─── Salary Cycle mappers ─────────────────────────────────────────────────────

fun com.salarytracker.pro.data.db.entities.SalaryCycleEntity.toDomain() = SalaryCycle(
    id = id,
    cycleStartDate = cycleStartDate,
    cycleEndDate = cycleEndDate,
    salaryAmount = salaryAmount,
    sourceBankTransactionId = sourceBankTransactionId,
    isManuallyCreated = isManuallyCreated,
    label = label,
    createdAt = createdAt
)

fun SalaryCycle.toEntity() = com.salarytracker.pro.data.db.entities.SalaryCycleEntity(
    id = id,
    cycleStartDate = cycleStartDate,
    cycleEndDate = cycleEndDate,
    salaryAmount = salaryAmount,
    sourceBankTransactionId = sourceBankTransactionId,
    isManuallyCreated = isManuallyCreated,
    label = label,
    createdAt = createdAt,
    updatedAt = System.currentTimeMillis()
)
