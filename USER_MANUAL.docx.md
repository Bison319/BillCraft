# BillCraft - User Manual
## Billing & Payment Tracking Platform

**Version:** 1.0  
**Date:** May 14, 2026  
**Application URL:** http://localhost:8080

---

## Table of Contents

1. [Getting Started](#1-getting-started)
2. [Login Screen](#2-login-screen)
3. [Dashboard](#3-dashboard)
4. [Customers](#4-customers)
5. [Products](#5-products)
6. [Invoices](#6-invoices)
7. [Payments](#7-payments)
8. [Reports](#8-reports)
9. [Developer Tools](#9-developer-tools)
10. [Typical Workflow](#10-typical-workflow)

---

## 1. Getting Started

### Starting the Application

1. Open a terminal at `D:\BillWood\billcraft-local`
2. Run: `mvn clean spring-boot:run -q`
3. Wait for the message: **"Started BillCraftApplication"**
4. Open browser and go to **http://localhost:8080**

### System Requirements

- Java 21
- Maven 3.9+
- Any modern web browser (Chrome, Edge, Firefox)

### Pre-loaded Data

The application comes pre-seeded with:
- **4 user accounts** (admin, manager1, cashier1, accountant1)
- **15 customers** (timber/wood industry companies)
- **25 products** (wood planks, plywood sheets, MDF boards, etc.)

---

## 2. Login Screen

The first screen you see when opening the application.

### Layout
- Application logo and title "BillCraft"
- Username input field
- Password input field
- Login button

### How to Login

| Username     | Password      | Role       |
|-------------|---------------|------------|
| admin       | password123   | ADMIN      |
| manager1    | password123   | MANAGER    |
| cashier1    | password123   | CASHIER    |
| accountant1 | password123   | ACCOUNTANT |

1. Enter **Username** (pre-filled with "admin")
2. Enter **Password** (pre-filled with "password123")
3. Click **Login**
4. On success, you are redirected to the Dashboard

### Logout
- Click the red **Logout** button at the bottom of the left sidebar to return to the Login screen

---

## 3. Dashboard

The main overview screen, shown immediately after login.

### Layout

**Top Section — 4 Summary Cards:**

| Card              | Description                                      |
|-------------------|--------------------------------------------------|
| Total Sales       | Sum of all invoice amounts (₹)                   |
| Pending Payments  | Sum of all unpaid/partially paid amounts (₹)     |
| GST Collected     | Total GST amount across all invoices (₹)         |
| Total Invoices    | Count of all invoices in the system               |

**Bottom Section — Pending Dues Table:**

Displays the top 10 invoices that still have pending amounts. Columns:

| Column   | Description                                   |
|----------|-----------------------------------------------|
| Invoice  | Invoice number (e.g., INV-1001)               |
| Customer | Customer name                                 |
| Total    | Total invoice amount including GST             |
| Pending  | Remaining unpaid amount                        |
| Due Date | Payment due date                               |
| Status   | DRAFT / PARTIALLY_PAID / OVERDUE              |

### How to Use
- This screen auto-refreshes data each time you navigate to it
- Use it for a quick business health check at the start of each day

---

## 4. Customers

Manage your customer directory.

### Layout
- **Search bar** — Type to search customers by name or mobile number
- **"+ Add Customer" button** — Opens the new customer form
- **Customer table** — Lists all customers with actions

### Table Columns

| Column  | Description                    |
|---------|--------------------------------|
| Name    | Company/customer name          |
| Mobile  | Mobile number (unique)         |
| Email   | Email address                  |
| GST No  | GST registration number        |
| Actions | Edit and Delete buttons        |

### Adding a Customer

1. Click **"+ Add Customer"**
2. A modal form opens with these fields:

| Field       | Required | Description                        |
|-------------|----------|------------------------------------|
| Name        | Yes      | Customer/company name              |
| Mobile      | Yes      | Mobile number (must be unique)     |
| Email       | No       | Email address                      |
| Address     | No       | Full postal address                |
| GST Number  | No       | GST registration number            |

3. Fill in the details and click **Create**
4. The customer appears in the table

### Editing a Customer
1. Click **Edit** on any customer row
2. The same form opens pre-filled with existing data
3. Modify fields and click **Update**

### Deleting a Customer
1. Click **Del** on any customer row
2. Confirm the deletion in the popup dialog
3. The customer is soft-deleted (deactivated)

### Searching
- Type in the search bar — results filter automatically as you type
- Search matches against customer name and mobile number

---

## 5. Products

Manage your product/inventory catalog.

### Layout
- **Search bar** — Search products by name or category
- **"+ Add Product" button** — Opens the new product form
- **Product table** — Lists all products

### Table Columns

| Column   | Description                           |
|----------|---------------------------------------|
| Name     | Product name                          |
| Category | Product category (Teak, Pine, etc.)   |
| Price    | Unit price in ₹                       |
| GST%     | GST percentage applied                |
| Stock    | Current stock quantity                 |
| Actions  | Edit button                           |

### Adding a Product

1. Click **"+ Add Product"**
2. Fill in the form:

| Field        | Required | Description                      |
|--------------|----------|----------------------------------|
| Product Name | Yes      | Full product name                |
| Category     | Yes      | Category (Teak, Plywood, etc.)   |
| Stock Qty    | Yes      | Initial stock quantity            |
| Unit Price   | Yes      | Price per unit in ₹              |
| GST %        | Yes      | GST rate (default: 18%)          |

3. Click **Create**

### Editing a Product
1. Click **Edit** on any product row
2. Modify fields and click **Update**

### Pre-loaded Product Categories

| Category       | Example Products                    | GST Rate |
|---------------|--------------------------------------|----------|
| Teak          | Teak Wood Plank 6ft/8ft, Teak Log   | 18%      |
| Rosewood      | Rosewood Panel 4x8, Beam 10ft       | 18%      |
| Pine          | Pine Wood Plank 6ft, Board 4x4      | 12%      |
| Plywood       | Plywood Sheet 6mm/12mm/18mm         | 18%      |
| MDF           | MDF Board 4x8, 4x6                  | 18%      |
| Sal           | Sal Wood Beam 8ft, Plank 6ft        | 12%      |
| Cedar         | Cedar Wood Log, Plank 6ft           | 18%      |
| Bamboo        | Bamboo Panel 4x8                    | 5%       |
| Veneer        | Veneer Sheet (Teak/Walnut)           | 18%      |
| Particle Board| Particle Board 4x8                  | 18%      |

---

## 6. Invoices

Create and manage billing invoices — the core feature of the application.

### Layout
- **Status filter dropdown** — Filter invoices by status
- **"+ Create Invoice" button** — Opens the invoice creation form
- **Invoice table** — Lists all invoices

### Table Columns

| Column    | Description                           |
|-----------|---------------------------------------|
| Invoice # | Auto-generated number (INV-1001...)  |
| Customer  | Customer name                         |
| Amount    | Total amount including GST            |
| Paid      | Amount paid so far                    |
| Pending   | Remaining amount to be paid           |
| Status    | Current invoice status                |
| Actions   | "Pay" button to record payment        |

### Invoice Statuses

| Status         | Color  | Meaning                                  |
|----------------|--------|------------------------------------------|
| DRAFT          | Blue   | Newly created, no payment received       |
| PARTIALLY_PAID | Orange | Some payment received, balance pending   |
| PAID           | Green  | Fully paid                               |
| OVERDUE        | Red    | Past due date, payment still pending     |
| CANCELLED      | Grey   | Invoice has been cancelled               |

### Creating an Invoice

1. Click **"+ Create Invoice"**

2. **Select or Create a Customer:**
   - Start typing the customer name in the **Customer** field
   - A dropdown appears showing matching existing customers (name + mobile)
   - **Existing customer:** Click on a customer from the dropdown to select them
   - **New customer:** If the customer doesn't exist, click **"+ Create new customer"** at the bottom of the dropdown. A panel appears with fields:

   | Field       | Required | Description                      |
   |-------------|----------|----------------------------------|
   | Mobile      | Yes      | Mobile number (must be unique)   |
   | Email       | No       | Email address                    |
   | Address     | No       | Full postal address              |
   | GST Number  | No       | GST registration number          |

   The new customer will be automatically created when you submit the invoice.

3. Set optional fields:

| Field    | Required | Description                           |
|----------|----------|---------------------------------------|
| Due Date | No       | Payment due date (date picker)        |
| Notes    | No       | Any additional notes                  |

4. **Add line items** — at least one item is required:
   - Click the **Product** dropdown to see all available products
   - **Existing product:** Select a product — the **Unit Price** and **GST%** auto-fill from the product master
   - **New product:** Select **"+ Add New Product"** from the dropdown. Additional fields appear:

   | Field        | Required | Description                           |
   |--------------|----------|---------------------------------------|
   | Product Name | Yes      | Name of the new product               |
   | Category     | No       | Category (defaults to "General")      |

   The new product will be automatically created when you submit the invoice.

   - Adjust **Qty**, **Unit Price**, and **GST%** as needed
   - Click **"+ Add Item"** to add more line items
   - Click the red **✕** button to remove a line item

5. Click **"Create Invoice"** to save

### How GST is Calculated

For each line item:
- **Line Amount** = Unit Price × Quantity
- **GST Amount** = Line Amount × (GST% / 100)
- **Item Total** = Line Amount + GST Amount

For the invoice:
- **Total Amount** = Sum of all Item Totals
- **Total GST** = Sum of all GST Amounts
- **Pending Amount** = Total Amount (initially)

### Quick Payment from Invoice Table
- Click the green **"Pay"** button on any invoice row
- This opens the Payment form with Invoice ID and Customer ID pre-filled

### Filtering Invoices
- Use the dropdown to filter: All / Draft / Partially Paid / Paid / Overdue

---

## 7. Payments

Record and track all payments received against invoices.

### Layout
- **"+ Record Payment" button** — Opens the payment form
- **Payment table** — Lists all recorded payments

### Table Columns

| Column    | Description                              |
|-----------|------------------------------------------|
| Invoice   | Invoice number this payment is for       |
| Customer  | Customer who made the payment            |
| Amount    | Payment amount in ₹                     |
| Method    | Payment method used                      |
| Reference | Transaction reference number             |
| Date      | Date/time the payment was recorded       |

### Recording a Payment

1. Click **"+ Record Payment"** (or **"Pay"** from the Invoices table)
2. Fill in the form:

| Field            | Required | Description                              |
|------------------|----------|------------------------------------------|
| Invoice ID       | Yes      | Numeric ID of the invoice being paid     |
| Customer ID      | Yes      | Numeric ID of the paying customer        |
| Amount           | Yes      | Payment amount in ₹                     |
| Method           | Yes      | CASH / UPI / BANK_TRANSFER / CARD       |
| Transaction Ref  | No       | Bank/UPI reference number                |
| Notes            | No       | Additional payment notes                 |

3. Click **"Record Payment"**

### What Happens After a Payment

- The payment is saved to the database
- The invoice's **Paid Amount** is updated automatically
- The invoice's **Pending Amount** is recalculated
- The invoice **Status** changes automatically:
  - Partial payment → **PARTIALLY_PAID**
  - Full payment (paid ≥ total) → **PAID**
- Dashboard stats are updated

### Payment Methods

| Method        | Use Case                        |
|---------------|---------------------------------|
| CASH          | Cash payment at counter         |
| UPI           | UPI / Google Pay / PhonePe      |
| BANK_TRANSFER | NEFT / RTGS / IMPS              |
| CARD          | Debit or credit card            |

### Important Rules
- Payment amount **cannot exceed** the invoice's pending amount
- Multiple partial payments can be made against the same invoice
- Each payment is recorded as a separate transaction

---

## 8. Reports

Access business analytics and reports.

### Layout
Four clickable report cards, plus a report display area below.

### Available Reports

#### 8.1 Daily Sales Report
- Click the **"Daily Sales Report"** card
- Shows:
  - Today's date
  - Total sales amount for today
  - Number of transactions
  - Breakdown by payment mode (Cash, UPI, Bank Transfer, Card)

#### 8.2 Outstanding Dues
- Click the **"Outstanding Dues"** card
- Shows a table of all invoices with pending payments:
  - Invoice number
  - Customer name
  - Pending amount
  - Due date

#### 8.3 GST Report
- Click the **"GST Report"** card
- Shows:
  - Total GST collected across all invoices
  - Table with per-invoice GST breakdown:
    - Invoice number, Customer, Total amount, GST amount

#### 8.4 Payment Analytics
- Click the **"Payment Analytics"** card
- Shows:
  - Total number of payments
  - Breakdown by payment mode with amount and transaction count

---

## 9. Developer Tools

### Swagger UI (API Documentation)
- URL: **http://localhost:8080/swagger-ui.html**
- Interactive API documentation for all REST endpoints
- Test any API directly from the browser

### H2 Database Console
- URL: **http://localhost:8080/h2-console**
- Settings:
  - JDBC URL: `jdbc:h2:mem:billcraftdb`
  - Username: `sa`
  - Password: *(leave empty)*
- View and query all database tables directly

### API Endpoints Summary

| Method | Endpoint                        | Description              |
|--------|---------------------------------|--------------------------|
| POST   | /api/v1/auth/login              | Login                    |
| POST   | /api/v1/auth/register           | Register new user        |
| GET    | /api/v1/customers               | List/search customers    |
| POST   | /api/v1/customers               | Create customer          |
| PUT    | /api/v1/customers/{id}          | Update customer          |
| DELETE | /api/v1/customers/{id}          | Delete customer          |
| GET    | /api/v1/products                | List/search products     |
| POST   | /api/v1/products                | Create product           |
| PUT    | /api/v1/products/{id}           | Update product           |
| GET    | /api/v1/invoices                | List/search invoices     |
| POST   | /api/v1/invoices                | Create invoice           |
| GET    | /api/v1/invoices/pending-dues   | Get pending invoices     |
| POST   | /api/v1/payments                | Record payment           |
| GET    | /api/v1/payments                | List all payments        |
| GET    | /api/v1/reports/dashboard       | Dashboard summary        |
| GET    | /api/v1/reports/sales/daily     | Daily sales report       |
| GET    | /api/v1/reports/outstanding-dues| Outstanding dues report  |
| GET    | /api/v1/reports/gst             | GST report               |
| GET    | /api/v1/reports/payment-analytics| Payment analytics       |

---

## 10. Typical Workflow

Here is the recommended step-by-step workflow for daily operations:

### Initial Setup (One-time)
```
Step 1: Login as admin
Step 2: Go to Customers → Add all your customers
Step 3: Go to Products → Add all your products with prices and GST rates
```

### Daily Operations
```
Step 1: Login
Step 2: Check Dashboard for pending dues and business summary
Step 3: Go to Invoices → Create Invoice for each sale
         - Type customer name (select existing or create new)
         - Select products from dropdown (or add new product inline)
         - Price and GST auto-fill from product master
         - Adjust quantity as needed
         - Set due date
         - Click Create
Step 4: When payment is received:
         - Go to Invoices → Click "Pay" on the invoice
         - OR go to Payments → Record Payment
         - Enter amount, payment method, and reference
Step 5: Check Reports for daily sales summary and outstanding dues
```

### End-of-Day Routine
```
Step 1: Go to Reports → Daily Sales Report
         - Verify total sales and payment mode breakdown
Step 2: Go to Reports → Outstanding Dues
         - Review pending payments and follow up
Step 3: Go to Reports → GST Report
         - Track GST collected for compliance
```

---

## Quick Reference Card

| Action                    | Navigation                              |
|---------------------------|-----------------------------------------|
| View business summary     | Sidebar → Dashboard                     |
| Add a new customer        | Sidebar → Customers → "+ Add Customer"  |
| Add a new product         | Sidebar → Products → "+ Add Product"    |
| Create a bill/invoice     | Sidebar → Invoices → "+ Create Invoice" |
| Record a payment          | Sidebar → Payments → "+ Record Payment" |
| Quick pay on invoice      | Sidebar → Invoices → "Pay" button       |
| View daily sales          | Sidebar → Reports → Daily Sales Report  |
| View pending payments     | Sidebar → Reports → Outstanding Dues    |
| View GST summary          | Sidebar → Reports → GST Report          |
| View payment breakdown    | Sidebar → Reports → Payment Analytics   |

---

*BillCraft v1.0 — Timber & Wood Industry Billing Platform*
