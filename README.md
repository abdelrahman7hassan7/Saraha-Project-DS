# Saraha

Saraha is a small Java app with a browser interface for use on your local network. The original Swing interface remains available; the container runs the web interface.

## Run with Docker Compose

From this folder, run:

```sh
docker compose up -d --build
```

Open `http://<host-ip>:9080`. The `data` directory stores accounts, messages, and favorites, so keep it when updating the app.

## TrueNAS SCALE

TrueNAS 24.10 and later supports custom apps with Docker Compose. First create a dataset for the app source and copy `Dockerfile`, `SarahaProjectDS.java`, `SarahaGUI.java`, and `SarahaWeb.java` into it. Create a separate dataset for app data. The container runs as UID `10001`, so give that UID write access to the data dataset (or adjust the Dockerfile user and dataset ACL together).

In **Apps → Discover → Install via YAML**, use the contents of `truenas-compose.example.yaml`. Replace both `/mnt/YOUR_POOL/...` paths with the real dataset paths. TrueNAS builds the image from the source dataset and mounts the data dataset at `/data`. If your TrueNAS release does not accept a local `build.context`, build and publish the image to a container registry, then replace `build` with `image: your-registry/saraha:tag`.

After the app starts, open `http://<truenas-ip>:9080` from a device on your home network. The UI also provides an App Web Portal option on releases that support it.

Keep this app on your trusted LAN. The current project stores passwords as plain text, so do not expose its port directly to the internet.
