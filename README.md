# The Paw Shop Management System

A Java Swing-based desktop application for managing a pet supplies shop with role-based access control, inventory management, and transaction processing.

## Features

### General Features
- **Welcome Screen**: Attractive welcome interface with background image
- **User Authentication**: Secure login system with role-based access
- **Pet Supplies Management**: Complete CRUD operations for inventory
- **Category Management**: Organize products by categories
- **Transaction Processing**: Process sales with cart functionality
- **Transaction History**: Track all completed transactions
- **System Logging**: Monitor user activity and system events
- **Modern GUI**: Beautiful gradient-based user interface

### Cashier Features
- View pet supplies inventory
- Add new pet supplies to inventory
- Search for pet supplies by ID or name
- Manage product categories
- Process transactions (sales)
- View and manage shopping cart

### Manager Features
- All cashier features, plus:
- Update existing pet supplies
- Remove pet supplies from inventory
- Create new user accounts (Cashier/Manager)
- View system logs

## System Requirements

- **Java Development Kit (JDK)**: Version 8 or higher
- **Java Runtime Environment (JRE)**: Version 8 or higher
- **Operating System**: Windows, macOS, or Linux

## Installation

1. **Clone or download** this repository to your local machine

2. **Ensure Java is installed**:
   ```bash
   java -version
   ```

3. **Compile the Java files**:
   ```bash
   javac src/*.java -d out
   ```

4. **Ensure the following files are in the project root**:
   - `background.jpg` (for welcome screen)
   - `user_accounts.txt` (user credentials - will be created if missing)
   - `pet_supplies.txt` (inventory data - will be created if missing)
   - `categories.txt` (product categories - will be created if missing)
   - `cart.txt` (shopping cart - will be created if missing)
   - `transactionHistory.txt` (transaction records - will be created if missing)
   - `active_users.txt` (user activity log - will be created if missing)

## Running the Application

### From Command Line:
```bash
java -cp out Main
```

Or if compiled in the default location:
```bash
java -cp src Main
```

### From IDE:
Run the `Main.java` file from your IDE (IntelliJ IDEA, Eclipse, NetBeans, etc.)

## Usage

### First Time Setup

1. The application will create necessary data files if they don't exist
2. You'll need at least one user account to log in
3. If no accounts exist, you may need to manually create a `user_accounts.txt` file with the format:
   ```
   username,password,role
   ```
   For example:
   ```
   manager,admin123,Manager
   cashier1,pass123,Cashier
   ```

### User Login

1. Launch the application
2. Click "Proceed to Login" on the welcome screen
3. Enter your username and password
4. Based on your role, you'll be directed to either:
   - **Manager Dashboard** (full access)
   - **Cashier Dashboard** (limited access)

### Adding Pet Supplies

1. Select "Add Pet Supply" from the dashboard
2. Enter:
   - Product ID
   - Product Name
   - Category (select existing or add new)
   - Price (e.g., 100.50)
   - Stock quantity
3. Click OK to save

**Note**: If a product with the same ID, name, and category already exists, the stock will be increased instead of creating a duplicate.

### Processing Transactions

1. Select "Process Transaction"
2. Search for products using the search bar
3. Click on a product in the table to add it to cart
4. Enter the quantity when prompted
5. View cart to see selected items
6. Click "Complete Transaction" to finalize the sale
7. Stock will be automatically updated

## Project Structure

```
The Paw Shop/
├── src/
│   ├── Main.java                 # Entry point, welcome screen
│   ├── BaseLoginPage.java        # Base login functionality
│   ├── LoginPage.java            # Login implementation
│   ├── CashierSystem.java        # Cashier dashboard and features
│   ├── ManagerSystem.java        # Manager dashboard and features
│   ├── Category.java             # Category management
│   ├── TransactionHandler.java   # Transaction processing
│   └── SystemLog.java            # System logging functionality
├── background.jpg                 # Welcome screen background image
├── user_accounts.txt             # User credentials and roles
├── pet_supplies.txt              # Inventory data
├── categories.txt                # Product categories
├── cart.txt                      # Shopping cart data
├── transactionHistory.txt        # Transaction records
├── active_users.txt              # User activity log
└── README.md                     # This file
```

## Data File Formats

### user_accounts.txt
```
username,password,role
manager,admin123,Manager
cashier1,pass123,Cashier
```

### pet_supplies.txt
```
ID001 | Dog Food | Food | Rs150.50 | Stock: 100
ID002 | Cat Litter | Accessories | Rs75.00 | Stock: 50
```

### categories.txt
```
Food
Accessories
Toys
Grooming
```

### transactionHistory.txt
```
Transaction: Total Rs225.50 | Items: 2
Transaction: Total Rs150.00 | Items: 1
```

### cart.txt
```
ID001 | Dog Food | Rs150.50 | Quantity: 2
ID002 | Cat Litter | Rs75.00 | Quantity: 1
```

### active_users.txt
```
User: manager logged in at 2024-01-15 10:30:00
User: cashier1 logged in at 2024-01-15 11:15:00
```

## Technologies Used

- **Java Swing**: GUI framework
- **Java I/O**: File handling for data persistence
- **Java Collections**: Data structures (ArrayList, HashMap)

## Key Classes

- **Main**: Application entry point with welcome screen
- **LoginPage**: Handles user authentication
- **CashierSystem**: Cashier dashboard and operations
- **ManagerSystem**: Manager dashboard with extended features
- **Category**: Manages product categories
- **TransactionHandler**: Handles sales transactions
- **SystemLog**: System activity logging

## Notes

- All data is stored in plain text files
- The application automatically creates missing data files
- Stock levels are automatically updated when transactions are completed
- User activity is logged to `active_users.txt`
- The background image (`background.jpg`) is required for the welcome screen

## Future Enhancements

Potential improvements for future versions:
- Database integration (replace text files)
- Password encryption
- Receipt printing
- Advanced reporting and analytics
- Inventory alerts (low stock warnings)
- Multi-currency support
- Barcode scanning integration

## License

This project is provided as-is for educational purposes.

## Author

The Paw Shop Management System

---

For issues or questions, please check the code comments or refer to the Java documentation for Swing components.

