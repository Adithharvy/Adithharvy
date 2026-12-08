# Python, SQL, machine learning and full-stack development

## Full-stack project · Occasio

[Birthday and Occasion Reminder — source and setup](projects/occasion-reminder)

React, Spring Boot and PostgreSQL application with JWT authentication, user-scoped REST APIs, annual recurrence and leap-day handling, a 30-day dashboard, a monthly calendar, search/filtering and validated CSV import.

Includes Flyway migrations, JUnit/Mockito tests, a frontend dependency lockfile, Docker/local setup instructions and a [verification record](projects/occasion-reminder/VERIFICATION.md). Built with AI assistance; scope and usage are documented in the project README.


## Maritime and Earth observation demos

- [Port Turnaround Simulator](projects/port-turnaround-simulator) compares berth and crane capacity across paired synthetic vessel arrivals.
- [Satellite Flood Change Explorer](projects/satellite-flood-change-explorer) compares a before/after water mask with an after-only baseline and shows threshold sensitivity and cloud gaps on a synthetic scene.

Both projects are AI-assisted portfolio prototypes. Each folder includes a runnable offline demo and reproducible checks.

## Start here · Iris classifier evaluation

[Open the one-minute demo and reproduce the results](https://github.com/Adithharvy/Adithharvy/tree/main/projects/iris-evaluation)

On the Iris dataset, logistic regression classified **143 of 150** held-out examples correctly across five stratified folds. The majority-class baseline classified **50 of 150** on the same splits. All seven errors were between versicolor and virginica. The evaluation script fits the scaler inside each training fold and prints both confusion matrices.

## SQL project

### Which support queue needs attention first?

The oldest open Payments ticket in this eight-ticket fictional dataset had waited **36 hours**. Its one completed ticket took **6 hours**. Looking only at completed tickets hides the longest wait. The report reconstructs each queue at a chosen UTC cutoff and tests how tickets opened or closed exactly at that time are counted.

[Read the analysis](https://github.com/Adithharvy/Adithharvy/tree/main/projects/support-queue) · [Inspect the SQL](https://github.com/Adithharvy/Adithharvy/blob/main/projects/support-queue/report.sql) · [See the boundary tests](https://github.com/Adithharvy/Adithharvy/blob/main/projects/support-queue/test_report.py)

## Run the SQL report tests

From the repository root:

```sh
python -m unittest discover -s projects/support-queue -v
```

## Internship experience

**AI/ML Intern · Srishti Innovative Educational Services**

Kazhakkoottam, Trivandrum · 8–19 June 2026 (two weeks) · Certificate of Participation `SIES2026060000265`.

Worked on Python machine-learning and data-analysis projects, including data preprocessing, visualization and model evaluation.

## Practice notebooks

[NumPy array practice](https://github.com/Adithharvy/AI-ML-Internship/blob/main/numpy.ipynb) covers vectors, matrices, numeric sequences and repeatable random samples.

## Selected job simulations

Completed through Forage on 30 June 2026.

- **Quantium · Data Analytics** — Prepared customer data and used experimentation and uplift testing to evaluate commercial impact. Credential ID `65GbAMZ3Sk3qXYDB8`.
- **Quantium · Software Engineering** — Processed data, built a Python Dash application and tested its behavior. Credential ID `4cHjB3Cct6TZq7gLv`.
- **British Airways · Data Science** — Modeled lounge eligibility at Heathrow Terminal 3 and predicted customer buying behaviour. Credential ID `fvChu3WRfwQPF6Zb3`.
- **Hewlett Packard Enterprise · Software Engineering** — Built a RESTful web service, added data upload functionality and created unit tests. Credential ID `EGmG3Di5NqzeYt8td`.

## Technical workshops

- **2-Day Cyber Security & Digital Forensics Workshop** · Bharat Space Education Research Centre, 20–21 June 2026. Certificate of attendance.
