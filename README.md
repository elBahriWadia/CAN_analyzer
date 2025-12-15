# 🏟️ CAN 2025 Spectator Behavior Analysis – Spring Batch Project

This repository contains a mini-project developed for the *Architecture Logicielle* module at **ENSA Agadir**.  
The goal of the project is to build a Spring Batch pipeline that processes spectator data collected during the **CAN 2025** football tournament hosted in Morocco.

The system ingests raw data from multiple sources (JSON and XML), validates and normalizes it, transforms it into a unified Java model, computes statistics such as match attendance and behavioral classification, and stores everything in a relational database.

---

## 📌 Project Overview

During the CAN 2025 event, different stadium systems export spectator information in two formats:

- **JSON** files (from electronic entry gates)
- **XML** files (from other information systems)

Although the formats differ, the data content is identical.  
This project implements a Spring Batch workflow that processes both formats uniformly.

---

## 🛠️ Features of the Batch Pipeline

### **1. Reading JSON & XML Files**
- A **JSON Reader** loads flat JSON files.
- An **XML Reader** loads structured XML files.
- Both readers output the same Java domain model (`SpectatorEntry`).

---

### **2. Validation & Normalization**
The Processor performs:
- Validation of fields (age, identifiers, required values, formats)
- Normalization of seat location (tribune, bloc, rang, siège)
- Basic consistency checks
- Optional filtering of invalid entries

---

### **3. Derived Analysis**
The batch computes values that do not exist in the raw data, including:

- **Total number of matches attended per spectator**
- **Behavioral classification** based on attendance count:

| Matches Attended | Category                |
|------------------|--------------------------|
| 1                | Première visite          |
| 2–3              | Spectateur occasionnel   |
| 4–6              | Spectateur régulier      |
| > 6              | Super fan                |

These analytics are appended to the processed output.

---

### **4. Writing to a Relational Database**
Final data is stored across three relational tables:

- **spectators** — unique spectator information
- **entries** — individual match entries
- **statistics** — derived metrics and behavioral classification

This structure supports reporting, dashboards, or further batch jobs.

---

## 📊 Examples of Derived Statistics

Once processed, the system enables insight generation such as:

- Number of matches per spectator
- Distribution by nationality
- Distribution by ticket type (VIP, Standard, etc.)
- Gate occupancy frequency
- Average arrival time
- Fidelity score (matches attended / total matches)
- Top 10 most active spectators
- Attendance by tribune / bloc / rang
- Match-by-match attendance evolution
- Minimum and maximum arrival times

---

## 📁 Repository Contents

This project includes:

- Spring Batch configuration (Job, Steps, Readers, Processor, Writer)
- Java domain models
- JSON and XML test files
- Database schema (SQL)
- Utility components and normalizers

---

## 🎯 Skills Demonstrated

- Reading and validating multi-format datasets
- Designing a data-processing pipeline with Spring Batch
- Data transformation and consolidation
- Derived statistical computation
- Relational data modeling with Spring Data or JDBC
- Clean architecture and modular design practices

---

## 📚 Academic Context

This project is part of the coursework for the academic year **2025–2026** at **ENSA Agadir**, supervised by **Mr. El Yaakoubi**.

---
