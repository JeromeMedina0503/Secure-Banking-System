# SecureBank: Authenticated Client-Server ATM System

## Overview
SecureBank is a secure banking application developed in Java that simulates a real-world banking environment comprising a bank server and ATM client machines. The system supports core financial operations including account registration, user authentication, fund deposits, withdrawals, balance inquiries, and account deletion.

## Security Architecture
The system is built with a multi-layered security protocol designed to ensure confidentiality, integrity, and mutual authentication against common network attacks like eavesdropping and message tampering.

* **Authenticated Key Distribution:** The client and server establish a secure session using an authenticated key distribution protocol. Upon successful verification of credentials, the server generates an AES-128 Master Secret Key to share with the client.
* **Key Derivation Strategy:** To improve security, the Master Secret is used to derive two separate keys: an AES encryption key for confidentiality and an HMAC-SHA256 key for message authentication codes (MAC).
* **Replay Attack Prevention:** The system neutralizes replay attacks by employing cryptographic timestamping. The client appends the current system time in milliseconds to the payload before HMAC signature generation and AES encryption. The server validates this timestamp using an expiration window and a monotonic sequence check.
* **Secure Data Storage:** User passwords are securely stored as hashed values using the SHA-256 algorithm.
* **Audit Logging:** All significant system events and user actions are tracked in an audit log. To prevent data breaches, these logs are stored in both plaintext (for debugging) and encrypted formats.

## Core Features
* **User Authentication:** Secure login using hashed credentials preventing unauthorized access.
* **Financial Transactions:** Deposits, withdrawals, and balance viewing with input validation to prevent edge cases like negative deposits or overdraft attempts.
* **Account Management:** Secure registration workflow and permanent account deletion functionality.
* **Graphical User Interface (GUI):** A user-friendly frontend built with the Java JSwing framework.

## Tech Stack
* **Language:** Java 17
* **Networking:** Java Socket Programming
* **Build Tool:** Gradle
* **Frontend:** Java Swing (JSwing)

## Setup & Installation
To compile and run the project locally, ensure you have Java Version 17 and Gradle installed. Run the following commands in your terminal from the root project directory:

```bash
# 1. Build the project
./gradlew build

# 2. Install the distribution
./gradlew installDist

# 3. Start the Bank Server (Run this in Terminal 1)
java -cp ".\build\install\COE817_Project\lib\*" frontend.Server

# 4. Start the ATM Client (Run this in Terminal 2)
java -cp ".\build\install\COE817_Project\lib\*" frontend.Client
