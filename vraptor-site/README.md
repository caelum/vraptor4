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

`.github/workflows/site.yml` builds the site for every change to it, and publishes it only from the `website` branch:

* `website` describes the **latest final release**. Every change to the site pushed there goes live. Correct the published pages there, then merge `website` into `master` so that the next release has the correction too.
* `master` describes the **next release**. Document new features there, together with the code.

After a release, on `master`, change the version of VRaptor in `data/versions.toml`, and the version and checksum of the Javadoc in `.github/workflows/site.yml`. Then publish it by moving `website` to that commit, before `master` documents anything newer:

```bash
git push origin master:website
```

Git refuses this push if `website` has a correction that `master` doesn't. Merge `website` into `master` and try again.

In the repository settings, the source of Pages must be *GitHub Actions*. If there is a `github-pages` environment, it must also allow deployments from the `website` branch.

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
