# 🔒 Secure Code Playground

A full-stack web application for **real-time Java static code analysis** using [PMD](https://pmd.github.io/) to detect security issues, code smells, and best-practice violations.  
Built with **Spring Boot** (Java 17) for the backend and **React + Vite** for the frontend.

---

## ✨ Features
- 🖊 **In-browser Java code editor** — paste or write code and analyze instantly.
- 🔍 **Static analysis with PMD** — detects vulnerabilities like:
    - Hardcoded credentials
    - Empty `catch` blocks
    - Unused variables
    - SQL injection patterns
- 📊 **Severity levels** — findings are categorized as LOW, MEDIUM, or HIGH.
- 🌐 **Full-stack** — clean separation of backend (Java) and frontend (React).
- 🚀 **Deployable for free** — backend on Render.com, frontend on Netlify.

---

## 🛠 Tech Stack
### Backend
- Java 17 (Temurin ARM64 for Apple Silicon)
- Spring Boot 3.x
- Maven
- PMD 6.x (Java rulesets)
- JUnit 5 for testing

### Frontend
- React 18
- Vite
- TypeScript
- TailwindCSS (optional styling)