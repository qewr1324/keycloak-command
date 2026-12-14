- run

```bash
docker run -p 8080:8080 \
  -e KC_BOOTSTRAP_ADMIN_USERNAME=admin \
  -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin \
  -v /home/falcons/Desktop/keycloak-command/providers:/opt/keycloak/providers \
  quay.io/keycloak/keycloak:latest start-dev
```


- search
```text
http://localhost:8080/realms/test/account
```

- with this username
- baduser
- 123456