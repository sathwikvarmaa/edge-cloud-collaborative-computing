# 🔐 File and Text Encryption & Decryption Web App

This mini project is a secure, user-friendly **web application** for encrypting and decrypting both files and text. It implements **AES-256 encryption** for file protection and supports multiple classical ciphers for text security. Designed with privacy in mind, it ensures that no data is shared or stored externally.

## 🚀 Features

### 📁 File Encryption & Decryption
- **AES-256 (Advanced Encryption Standard)**
- Secure client-side encryption/decryption
- Drag-and-drop support for easy file handling
- No server upload — fully browser-based

### 📝 Text Encryption & Decryption
Supports four classical cryptographic algorithms:
- 🔑 **Vigenère Cipher**
- 💡 **Vernam Cipher**
- 🧮 **Hill Cipher**
- 🕵️‍♂️ **Playfair Cipher**

Each cipher includes:
- User-friendly UI to enter text and keys
- Instant encryption and decryption results
- Error checking for invalid inputs

## 🛠️ Tech Stack

- **Frontend**: HTML5, CSS3 (Dark Mode Styling), JavaScript
- **Crypto**: 
  - AES-256 via Web Crypto API
  - Classical cipher algorithms implemented in JavaScript
- **UX**: Intuitive and minimal UI with drag-and-drop file support

## 📸 Screenshots

> _Add screenshots of your UI for file encryption, and each cipher page here_

## 📂 Folder Structure

```plaintext
/
├── index.html                # Home page
├── aes.html                  # File encryption/decryption page
├── vigenere.html             # Vigenère cipher page
├── vernam.html               # Vernam cipher page
├── hill.html                 # Hill cipher page
├── playfair.html             # Playfair cipher page
├── js/
│   ├── aes.js                # AES-256 logic
│   ├── vigenere.js           # Vigenère logic
│   ├── vernam.js             # Vernam logic
│   ├── hill.js               # Hill logic
│   ├── playfair.js           # Playfair logic
├── css/
│   └── style.css             # Global dark theme styles
