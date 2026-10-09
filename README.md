# USAGE
- to start all services

```bash
make start-all 
```

- to start just mongo

```bash
make start-mongo
```

- to start discovery service

```bash
make start-discovery 
```


- to start prpduct service

```bash
make start-product 
```
- to stop the docker infrastructor

```bash
make stop 
```


# GUIDE

- FOR SECRET-KEY MUST BE 32BYTES

- Generate a PKCS12 keystore

  - run this script 

    ```bash 
    chmod +x scripts/generate-pr-certificate.sh
    ./scripts/generate-pr-certificate.sh
    ```