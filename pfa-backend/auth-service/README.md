# Auth service keys

The service needs an RSA key pair to sign access tokens. Private PEM files are
ignored by Git. On a fresh checkout, generate a local development pair before
starting the service:

```sh
./generate-dev-keys.sh
```

The script refuses to overwrite an existing private key. The generated pair is
for local development only. In production, provide `RSA_PUBLIC_KEY` and
`RSA_PRIVATE_KEY` as Spring resource locations for your managed key pair; never
use a development private key in a deployed environment.
