# www.vraptor.org

The site is built with [Hugo](https://gohugo.io), from its container image, so Docker is all you need. Run the commands below in this folder.

Preview at http://localhost:1313, updating as you edit:

```bash
docker run --rm -it -u "$(id -u):$(id -g)" -v "$PWD":/project -p 1313:1313 \
  ghcr.io/gohugoio/hugo@sha256:bd355c16cf540a47177e25ec832ab7588dc0d322b724e64987e5bbd880ba49ae \
  server --bind 0.0.0.0 --baseURL http://localhost:1313 --noBuildLock --renderToMemory
```

Build into `public`, the way CI does:

```bash
docker run --rm -u "$(id -u):$(id -g)" -v "$PWD":/project \
  ghcr.io/gohugoio/hugo@sha256:bd355c16cf540a47177e25ec832ab7588dc0d322b724e64987e5bbd880ba49ae \
  build --noBuildLock --panicOnWarning
```

# Publishing

`.github/workflows/site.yml` builds the site for every pull request that changes it, and publishes it when the change reaches `master`. So `master` must always describe the **latest final release**. Keep the documentation of unreleased features on a branch until the release.

After a release, change the version of VRaptor in `data/versions.toml`, and the version and checksum of the Javadoc in `.github/workflows/site.yml`.

# Writing

* Pages are Markdown files in `content/en` and `content/pt`. Every page exists in both languages, with a translated file name, so change both.
* `content/en/docs/converters.md` is served at `/en/docs/converters/`. Don't rename published pages without adding the old address to `aliases`.
* A new page also needs a link in the menu, in `data/nav.json`.
* Write the version of VRaptor as `{{< version "vraptor" >}}` and the version of a plugin as `{{< version "vraptor-jpa" >}}`. They come from `data/versions.toml`.
* The first line of a code block says the language: `java`, `xml`, `jsp`, `html`, `javascript`, `properties` or `bash`.

```
~~~
#!java
System.out.println("VRaptor");
~~~
```
