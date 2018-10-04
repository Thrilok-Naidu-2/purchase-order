### API-Console

Dockerfile is in the root of the project.

```bash
docker build . -t es/api-console
```

Was trying new api-console version.
```bash
npm i -g api-console-cli
api-console build resources/contract/raml/api.raml 
api-console serve build/
```