<a id="readme-top"></a>

[![Forks][forks-shield]][forks-url]
[![Stargazers][stars-shield]][stars-url]
[![Issues][issues-shield]][issues-url]

<br />
<div align="center">
  <h3 align="center">Secure Mail Client</h3>

  <p align="center">
    A hybrid encrypted & digitally signed email client supporting both Java Swing GUI and Linux CLI modes, backed by PostgreSQL and Postfix/Dovecot.
    <br />
    <a href="https://github.com/khgngx/Internal-Encrypted-Email--Linux"><strong>Explore the docs »</strong></a>
    <br />
    <br />
    <a href="https://github.com/khgngx/Internal-Encrypted-Email--Linux/issues/new?labels=bug">Report Bug</a>
    &middot;
    <a href="https://github.com/khgngx/Internal-Encrypted-Email--Linux/issues/new?labels=enhancement">Request Feature</a>
  </p>
</div>

<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
        <li><a href="#architecture">Architecture</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#contributing">Contributing</a></li>
    <li><a href="#license">License</a></li>
    <li><a href="#contact">Contact</a></li>
    <li><a href="#collaborators">Collaborators</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>

## About The Project

**Secure Mail Client** is a Java email application built for Network Programming, System Programming, and Linux & Open Source courses. It provides end-to-end encryption, digital signatures, and flexible deployment across Demo, GUI Remote, and Linux CLI Local modes.

### Key Features

* **End-to-End Encryption:** RSA + AES hybrid encryption.
* **Digital Signatures:** RSA signing and verification.
* **Dual Interface:** Desktop GUI (Java Swing) and Linux Terminal CLI.
* **PostgreSQL Storage:** Persists accounts, email history, and keys.
* **Multi-mode & Multi-user:** Supports `DEMO`, `GUI_REMOTE`, and `CLI_LOCAL` (Postfix + Dovecot) across Linux system users.

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

### Built With

* [![Java][Java-shield]][Java-url]
* [![Maven][Maven-shield]][Maven-url]
* [![PostgreSQL][Postgres-shield]][Postgres-url]
* [![Linux][Linux-shield]][Linux-url]

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

### Architecture

```txt
┌───────────────────┬────────────────────┐
│     GUI (Swing)   │     CLI (Ubuntu)   │
├───────────────────┴────────────────────┤
│             Core Services              │
│   Auth │ Mail │ Crypto │ Key │ History │
├────────────────────────────────────────┤
│         Infrastructure Layer           │
│   PostgreSQL │ SMTP/IMAP │ FileStore   │
└────────────────────────────────────────┘
```

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## Getting Started

### Prerequisites

* Java JDK & Apache Maven
* PostgreSQL
* Postfix + Dovecot (`sudo apt install postfix dovecot-imapd`) for `CLI_LOCAL` mode on Ubuntu/Linux

### Installation

1. Clone the repository
   ```sh
   git clone https://github.com/khgngx/Internal-Encrypted-Email--Linux.git
   cd Internal-Encrypted-Email--Linux
   ```
2. Run setup or build with Maven
   ```sh
   chmod +x setup.sh && ./setup.sh
   mvn clean package
   ```
   This produces `target/secure-mail-gui.jar` and `target/secure-mail-cli.jar`.

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## Usage

### Run Modes

* **DEMO Mode (default):** Uses built-in mock mail server and test data.
  ```sh
  java -jar target/secure-mail-gui.jar
  ```
* **GUI_REMOTE Mode:** Swing UI connected to a remote SMTP/IMAP server.
  ```sh
  java -Dapp.mode=GUI_REMOTE -jar target/secure-mail-gui.jar
  ```
* **CLI_LOCAL Mode:** Local mail exchange between Ubuntu users via Postfix + Dovecot.
  ```sh
  java -jar target/secure-mail-cli.jar
  ```

### Configuration Reference

* **Mail Server (`GUI_REMOTE` / `CLI_LOCAL`):** Configure `mail.smtp.host.*`, `mail.smtp.port.*`, `mail.imap.host.*`, `mail.imap.port.*`, and `mail.domain.remote`.
* **PostgreSQL:** `db.url=jdbc:postgresql://localhost:5432/securemail`, `db.user=securemail`, `db.password=secret`.

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## Roadmap

- [x] Phase 1: Multi-mode architecture & CLI base
- [ ] Phase 2: PostgreSQL integration
- [ ] Phase 3: Encryption & Signing pipeline
- [ ] Phase 4: Service refactoring
- [ ] Phase 5: Production deployment

See the [open issues](https://github.com/khgngx/Internal-Encrypted-Email--Linux/issues) for a full list of proposed features and known issues.

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## Contributing

Contributions are welcome!

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request


<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## License

No explicit license file is currently included in this repository. Contact the author for usage permissions.

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## Contact

Nguyen Van Khang - [@khgngx](https://github.com/khgngx)

Project Link: [https://github.com/khgngx/Internal-Encrypted-Email--Linux](https://github.com/khgngx/Internal-Encrypted-Email--Linux)

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## Collaborators

<p>
  <a href="https://github.com/khgngx"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/khgngx-dark.png"><img src=".github/assets/khgngx-light.png" width="140" alt="Khang (@khgngx)"></picture></a>&nbsp;&nbsp;&nbsp;<a href="https://antigravity.google/"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/anti-dark.png"><img src=".github/assets/anti-light.png" width="140" alt="Anti (Antigravity)"></picture></a>&nbsp;&nbsp;&nbsp;<a href="https://claude.ai/"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/claude-dark.png"><img src=".github/assets/claude-light.png" width="140" alt="Claude (Claude Code)"></picture></a>
</p>

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

## Acknowledgments

* [Apache Maven](https://maven.apache.org/)
* [Best-README-Template](https://github.com/othneildrew/Best-README-Template)

<p align="right"><a href="#readme-top"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/top-dark.svg"><img src=".github/assets/top-light.svg" width="26" height="26" alt="Back to top"></picture></a></p>

[forks-shield]: https://img.shields.io/github/forks/khgngx/Internal-Encrypted-Email--Linux.svg?style=for-the-badge
[forks-url]: https://github.com/khgngx/Internal-Encrypted-Email--Linux/network/members
[stars-shield]: https://img.shields.io/github/stars/khgngx/Internal-Encrypted-Email--Linux.svg?style=for-the-badge
[stars-url]: https://github.com/khgngx/Internal-Encrypted-Email--Linux/stargazers
[issues-shield]: https://img.shields.io/github/issues/khgngx/Internal-Encrypted-Email--Linux.svg?style=for-the-badge
[issues-url]: https://github.com/khgngx/Internal-Encrypted-Email--Linux/issues
[Java-shield]: https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[Java-url]: https://openjdk.org/
[Maven-shield]: https://img.shields.io/badge/Apache_Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white
[Maven-url]: https://maven.apache.org/
[Postgres-shield]: https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white
[Postgres-url]: https://www.postgresql.org/
[Linux-shield]: https://img.shields.io/badge/Linux-FCC624?style=for-the-badge&logo=linux&logoColor=black
[Linux-url]: https://www.linux.org/
