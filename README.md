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

### Prerequisites

- Linux 
- Git
- Docker Engine with Docker Compose
- Internet access
- Available host port 9090, or a configured alternative

### Configuration

From the repository root, enter the Jenkins directory.

```bash
cd infrastructure/jenkins
```

Create the local environment configuration.

```bash
cp .env.example .env
```

The default Jenkins dashboard port is 9090.
Change JENKINS_PORT in .env if necessary.

### Start Jenkins

```bash
docker compose -p mr-jenk-ci up -d
```

### Verify the installation

```bash
docker compose -p mr-jenk-ci ps
```

### Access Jenkins

Open http://localhost:9090 in a browser on the host machine.

Retrieve the initial administrator password locally.

```bash
docker exec mr-jenk-controller cat /var/jenkins_home/secrets/initialAdminPassword
```

Complete the setup wizard, install the suggested plugins
and create an administrator account.

### Required plugins

- Pipeline
- Git
- Credentials
- Credentials Binding
- JUnit

### Stop Jenkins

```bash
docker compose -p mr-jenk-ci down
```

Jenkins configuration is stored in a persistent named volume.

Avoid using the -v option unless you intentionally want
to delete the stored Jenkins data.