# PUREST – Setup Guide

This guide explains how to set up and run the project locally.

The project uses **Docker Compose** to run the backend services and their dependencies, while the **Angular frontend** runs locally using Angular CLI.

## Prerequisites

Make sure the following tools are installed:

- Git
- Docker
- Docker Compose
- Node.js and npm
- Angular CLI 22.2.4
- Make

Verify your installations:

```bash
git --version
docker --version
docker compose version
node --version
npm --version
make --version
```

## 1. Clone the Repository

```bash
git clone https://github.com/EmanZHD/buy-01.git
cd buy-01
```

## 2. Configure Environment Variables

Create your local environment file:

```bash
cp .env.example .env
```

Open `.env` and configure the required environment variables:

```bash
nano .env
```

> **Important:** Make sure all required variables are properly configured before continuing.

## 3. Generate Development Certificates

Generate the SSL certificates required by the backend services:

```bash
chmod +x scripts/generate-dev-certs.sh
bash ./scripts/generate-dev-certs.sh
```

Run this command before starting the Docker containers.

## 4. Start the Backend

The backend services and their dependencies are managed by Docker Compose.

From the project root, run:

```bash
make start-all
```

This command builds the required Docker images and starts the containers.

### Useful Backend Commands

| Command | Description |
|---|---|
| `make start-all` | Build and start all backend containers |
| `make stop` | Stop and remove containers |
| `make restart` | Restart all containers and rebuild images |
| `make rebuild` | Rebuild Docker images without cache |

You can also check the status of your containers:

```bash
docker compose ps
```

To follow the logs:

```bash
docker compose logs -f
```

## 5. Start the Frontend

Open a second terminal and navigate to the project root.

Install the frontend dependencies:

```bash
make setup-front
```

Start the Angular development server:

```bash
make start-front
```

The frontend will be available at:

**http://localhost:4200/**

## 6. Stop the Project

To stop the backend containers:

```bash
make stop
```

To stop the Angular development server, press:

```text
Ctrl + C
```

## 7. Recommended Development Workflow

After the initial setup, you only need two terminals.

**Terminal 1 – Backend**

```bash
make start-all
```

**Terminal 2 – Frontend**

```bash
make start-front
```

When you finish working:

```bash
make stop
```

Stop the Angular server separately using `Ctrl + C`.

---

## Project Structure

```text

```

## Jenkins infrastructure

On Linux, install Git and Docker with Docker Compose. The first image build needs internet access for Jenkins plugins and build tools.

### Start a fresh reviewer installation

From the repository root:

```bash
cd infrastructure/jenkins
cp .env.example .env
chmod 600 .env
```

Edit `.env` and set a private `JENKINS_ADMIN_PASSWORD`. The login name defaults to `admin`. Then run:

```bash
docker compose -p mr-jenk-ci up --build -d
```

Open [Jenkins](http://localhost:9090/) and sign in with the account from `.env`. Set `JENKINS_PORT` if port 9090 is occupied. The controller listens on the loopback interface. Under **Manage Jenkins → Nodes**, wait for **backend** to connect, then open **backend-tests → Build Now**. On a successful run, **Tests** shows the backend and frontend results. To troubleshoot startup, use `docker compose -p mr-jenk-ci logs jenkins-controller backend`.

### What each file configures

| File under `infrastructure/jenkins/` | Purpose |
| --- | --- |
| `compose.yaml` | Runs the controller and agent, mounts JCasC and keeps the controller data in a named volume. |
| `casc.yaml` | Sets the dashboard message, local admin account, permissions, zero controller executors, and one Linux agent named `backend` with one executor. |
| `controller/Dockerfile`, `controller/plugins.txt` | Install the required plugins before Jenkins starts. |
| `controller/pair-agent.groovy` | Places the agent's connection secret in a private volume shared with the inbound agent. |
| `controller/pipeline-job.xml` | Seeds the `backend-tests` job on first startup. It reads the root `Jenkinsfile` from the project's Git repository. |
| `agent/Dockerfile` | Provides Java, Maven, Node.js, npm, and Git for the pipeline. |

The root `Jenkinsfile` contains the build, test, and report stages. If you fork the project, update the repository and branch in both the job definition and the Jenkinsfile's checkout step.

### Existing installations and history

Fresh clones start with an empty build history. To move an existing installation, back up and restore the complete `jenkins-home` volume, including its secrets. Keep both the backup and `.env` private. To stop the stack and retain history, run `docker compose -p mr-jenk-ci down`.

Before applying this configuration to an existing controller, back up its home, set `JENKINS_ADMIN_ID` to the intended administrator, and set the desired password. JCasC applies the declared local login and authorization policy at startup. Stop the previous manually launched agent (for example, `docker stop mr-jenk-agent`) before starting Compose's replacement agent named `backend`. Keep the same Compose project name to reuse the existing controller volume. To evaluate the changes separately, use a different project name and dashboard port.
