<div align="center">

# 💰 FinPilot AI

### Your AI-Powered Personal Financial Intelligence Platform

[![Status](https://img.shields.io/badge/status-planning-orange)](#-status)
[![License](https://img.shields.io/badge/license-TBD-lightgrey)](#)
[![Frontend](https://img.shields.io/badge/frontend-React-20232A?logo=react)](#-tech-stack)
[![Backend](https://img.shields.io/badge/backend-Python-3776AB?logo=python&logoColor=white)](#-tech-stack)
[![AI](https://img.shields.io/badge/AI-Python%20%7C%20FastAPI%20%7C%20LangGraph-3776AB?logo=python&logoColor=white)](#-tech-stack)
[![Database](https://img.shields.io/badge/database-PostgreSQL-4169E1?logo=postgresql&logoColor=white)](#-tech-stack)

FinPilot AI aggregates a user's full financial life — bank accounts, cards,
investments, loans, insurance, and documents — into a single grounded,
explainable AI coaching layer. Every number shown to the user comes from a
**deterministic calculation engine**; the AI explains and recommends, it
never invents figures.

</div>

---

## 📚 Documentation

The following documents describe the product and planned implementation. They are maintained separately from this checkout.

| Doc | Contents |
|---|---|
| `00_Feature_Inventory` *(+ v2 addendum)* | 35 modules (501 features reported, 415 in the module totals pending reconciliation) — the source of truth for every Feature ID (`AUTH-*`, `EXP-*`, `AI-*`, etc.) |
| `01_PRD` *(+ Enterprise Addendum)* | Vision, personas, scope, functional/non-functional requirements, business rules, KPIs, release/compliance/governance strategy |
| `02_Product_Backlog` | Epics broken into tickets with business flows, rules, edge cases, and acceptance criteria |
| `03_AI_Design_Document` | Multi-agent AI architecture (Planner, Retrieval, Calculation, Coaching, Reflection, Compliance, Risk, Recommendation agents), RAG pipeline, guardrails |
| `04_UX_Documentation` / `05_Testing_Documentation` | Screen specs and test plans |

> 🔎 **Tip:** Every feature, ticket, and screen traces back to a Feature
> Inventory ID. Use that ID (e.g. `FPROF-001`) in the corresponding backend, frontend, and test work.

---

## 🗂️ Repository layout

```
backend/        Python — core domain, deterministic calculations, auth, consent
frontend/       React — web/mobile-web client
ai-service/     Python + FastAPI + LangGraph — multi-agent AI coaching layer
infra/          Docker Compose, database init, environment templates
```

This layout is planned for the rebuild. The directories have yet to be created.

---

## 🛠️ Tech stack

Python and React are the chosen technologies. The remaining tools are proposed for the rebuild.

<table>
<tr><td valign="top">

**Frontend**
- React
- TypeScript
- Tailwind CSS
- shadcn/ui
- TanStack Query
- Zustand
- React Hook Form + Zod
- Recharts

</td><td valign="top">

**Backend**
- Python
- FastAPI
- JWT + OAuth2
- PostgreSQL
- Redis

</td><td valign="top">

**AI**
- Python + FastAPI
- LangGraph (+ LangChain, selectively)
- OpenAI / Gemini
- Qdrant (vector DB)

</td><td valign="top">

**Infra**
- MinIO (local) / S3 (prod)
- RabbitMQ
- Docker + Docker Compose
- GitHub Actions

</td></tr>
</table>

---

## 🧭 Core principles

> These are non-negotiable across all code — every feature is reviewed against them.

- 🔢 **No AI-generated number without a deterministic source.** The language
  model explains and recommends; it never invents a figure. All financial
  math (Financial Health Score, XIRR, tax estimates, coverage gaps, EMI
  simulations) lives in versioned, auditable calculation logic.
- 🔐 **Consent is scoped, time-boxed, and revocable.** No financial account
  is linked without explicit, granular consent; every consent grant has a
  visible expiry and a one-tap revocation path.
- 📢 **Sponsored content is always disclosed and never blended into neutral
  analysis.** Any third-party product placement is visually separated from
  the platform's own recommendations.
- 🎓 **Educational, not licensed advice.** FinPilot AI never executes
  trades, moves money, or files taxes on a user's behalf — it informs and
  recommends only.
- 🔍 **Explainability over black-box advice.** Every score and
  recommendation is traceable to its inputs and logic, on demand.

---

## 🎨 Prototype history

Two standalone React files were used for early UX/product exploration, wrapped in
a minimal Vite build:

- `prototype/finpilot-prototype-v3.jsx` — the **consumer app** (onboarding →
  Home → Money → Wealth → Goals → Family → Rules → AI Coach → Notifications
  → Settings)
- `prototype/finpilot-admin-portal.jsx` — the **staff surface** (AI quality
  gates, incident triage, feature flags, compliance audit)

The prototype explored Wave 1 (Epics 1-5), parts of Epics 6-9, and the Enterprise Addendum. View the historical walkthrough and feature coverage table in Git.

```bash
git show bc68939:FinPilot_Demo_Guide_and_Coverage_Map.md
```

<details>
<summary><strong>What it is / isn't — click to expand</strong></summary>

<br>

It is **not** part of the production build:
- Uses inline styles instead of Tailwind/shadcn
- Hardcoded mock data instead of real API calls
- A direct client-side call to an LLM API instead of going through the
  backend/AI service
- Data is in-memory only and resets on reload — no real backend,
  persistence, or bank integrations

The prototype served as a design reference for the React frontend.

**Not simulated (by design):** real backend/persistence, actual
Account Aggregator/bank integrations, Document Intelligence & OCR upload
(M20–24), Knowledge Base (M18), Support surfaces (M31), login/2FA, true
multi-agent orchestration, and production security.

The prototype was removed during the reset. Its original run instructions remain available with `git show bc68939:README.md`.

</details>

---

## 🚀 Getting started

The workspace has been reset. There is currently no application to install or run. Setup and test commands will be added with the new project files.

**Planned prerequisites for local development**

| Requirement | Version |
|---|---|
| Python | To be confirmed |
| Node.js | To be confirmed |
| Docker Desktop | with WSL2 backend on Windows — for PostgreSQL, Redis, RabbitMQ, and MinIO via Docker Compose |

---

## 📍 Status

**Planning the rebuild.** The first planned epic is **Financial Onboarding & Aggregation**, starting with **Ticket 1.1 - Bank Account Linking via Consent Framework**. Implementation and testing are pending.

