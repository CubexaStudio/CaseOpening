# Ultimate CaseOpening

A **highly customizable, modular, and extensible CaseOpening system** designed for modern Minecraft servers.<br>
This project provides an advanced plugin for creating interactive case-opening experiences with full configuration control.

---

## 🚀 Features

* Fully **customizable** system: menus, commands, cases, animations, rewards, and more
* Includes a **custom** in-game **currency**, which players can use **to purchase cases**
* Beautiful **inventory-based** case-opening **animation** (GUI roll)
* Multiple reward types: **ITEM**, **MONEY**, **PERMISSION**, **GEMS**, **COMMAND**
* Supports all relevant databases: **SQLite**, **H2**, **MySQL**, **PostgreSQL**
* **High-performance** architecture optimized for modern servers
* Clean, extensive **API for developers**

---

## 📦 Installation

1. Download the version matching your server type (Spigot or Paper) from the [Releases Page](https://github.com/CubexaStudio/CaseOpening/releases)
2. Drop the plugin `.jar` into your `/plugins/` directory
3. Start or restart your server (DO NOT USE `/reload`)
4. Configure the plugin via the generated config files

---

## 📘 Documentation & Help

All documentation, including setup guides, API references, and configuration examples, can be found here:

➡️ **[View the Docs](https://cubexa.gitbook.io/docs/caseopening)**

If you need help or want to connect with the community, feel free to join the Discord server:

➡️ **[Join the Discord](https://discord.com/invite/pq7JnGbgJF)**

---

## 🧩 Why Two Separate Versions?

You will find two different builds of the CaseOpening:

**1. CaseOpening-Spigot**

**2. CaseOpening-Paper**

This is intentional.

Paper is becoming a hard fork of Spigot, evolving its own expanded API, internal optimizations, and behavior differences.<br>
While it is not fully separated yet, its ongoing divergence means that future features and performance improvements will increasingly rely on Paper-specific functionality.

To ensure the best experience on both platforms without compromising performance, CaseOpening is maintained as:

* A **Spigot version** for maximum compatibility
* A **Paper version** that takes advantage of Paper's enhanced capabilities

These are not simple build variants — Paper's hard-fork nature means core systems differ enough to require **separate, optimized implementations**

---

## ❤️ Contributing

Pull requests are welcome! Please refer to the [CONTRIBUTING GUIDELINES](./CONTRIBUTING.md) for a guide.

---

## 📄 License

This project is licensed under the **GNU General Public License v3 (GPLv3)**.

You are free to use, modify, and distribute this software.  
If you distribute this software, whether modified or unmodified (even the same version), you must also release it under the **GPLv3** License.

Please refer to the [LICENSE](./LICENSE) file for the full terms.

---

Enjoy building your ultimate CaseOpening experience 🎉