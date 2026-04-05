# JasperStudio - Single Endpoint JRXML to JASPER

This project exposes **one REST endpoint** that takes a JRXML file path and compiles it into a JASPER file in the **same parent folder** as the input file.

## Endpoint

- `POST /api/v1/conversions/convert`
- Request body:

```json
{
  "jrxmlPath": "/absolute/or/relative/path/to/file.jrxml"
}
```

The output file is generated automatically as:
- `<parent-folder>/<same-file-name>.jasper`

## Build and Run

```bash
mvn clean package
java -jar target/jasperstudio-1.0.0.jar
```

## Example Request

```bash
curl -X POST "http://localhost:8080/api/v1/conversions/convert" \
  -H "Content-Type: application/json" \
  -d '{
    "jrxmlPath": "./Change_SIM.jrxml"
  }'
```

## Response

Returns:
- source path
- output `.jasper` path
- success/message/timestamp

## Compatibility Note

To avoid runtime bytecode mismatch errors in downstream systems, compiler settings are pinned by default:
- `app.jasper.java-source=1.8`
- `app.jasper.java-target=1.8`

You can change these in `src/main/resources/application.yml` if your target runtime uses a different Java version.
