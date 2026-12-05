
# AeroPrice AI

## Intelligent Aircraft Pricing & Decision Automation

An independent portfolio project demonstrating the integration
of machine learning, agentic AI, retrieval-augmented generation
(RAG), and enterprise Java microservices for intelligent
private aviation pricing.

## Business Objective

Automate historical pricing analysis and recommend future
aircraft base price adjustments based on:

- Historical pricing decisions
- Aircraft demand forecasts
- Aircraft availability
- Cabin type and destination
- Seasonality and holidays
- Fuel cost fluctuations
- Business pricing policies

## Planned Capabilities

- Machine learning-based pricing predictions
- AI agent reasoning and tool calling
- RAG-based business policy retrieval
- Explainable pricing recommendations
- Human-in-the-loop approval
- Deterministic pricing governance
- Event-driven architecture
- Pricing decision audit and traceability
- Cloud deployment and monitoring

## Pricing Governance

Recommendations are eligible for automatic approval only
when both the absolute proposed adjustment and the change
from the current adjustment are within 2 percentage points,
and all additional business validations pass.

Recommendations outside these limits require human approval.

The AI agent cannot directly publish production pricing.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Machine Learning | Python 3.12, Scikit-learn, LightGBM |
| ML Platform | Azure Machine Learning |
| AI Agent | Microsoft Foundry |
| RAG | Azure AI Search |
| Database | Azure SQL Database |
| Messaging | Apache Kafka |
| Human Approval | Azure Logic Apps |
| Deployment | Azure Container Apps |
| Authentication | Microsoft Entra ID |
| Monitoring | Application Insights |

## Repository Structure

    AeroPrice-AI/
    ├── pricing-service/
    ├── ml-service/
    │   ├── data/
    │   ├── scripts/
    │   ├── models/
    │   └── tests/
    ├── pricing-agent/
    ├── rag-service/
    ├── database/
    ├── infrastructure/
    ├── docs/
    ├── .gitignore
    └── README.md

## Implementation Roadmap

- [ ] Day 1 - Historical data and database foundation
- [ ] Day 2 - ML model training and prediction
- [ ] Day 3 - RAG and knowledge retrieval
- [ ] Day 4 - AI agent and tool calling
- [ ] Day 5 - Human approval and pricing governance
- [ ] Day 6 - Kafka and end-to-end integration
- [ ] Day 7 - Deployment, evaluation and demonstration

## Project Status

Under active development.

## Data Disclaimer

This project uses synthetic aircraft pricing data.
It does not contain proprietary employer data,
customer information or confidential business rules.
