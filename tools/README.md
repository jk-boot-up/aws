# Tools

Local tools for the animated stories and the website. Nothing here uploads anything.

## Animations

`animkit` turns a short text file, `docs/animation.story`, into a narrated moving picture, `docs/animation.html`.

```bash
tools/animkit/animkit.sh check basics/iam     # is the story file right?
tools/animkit/animkit.sh build basics/iam     # voice it and write the page
tools/animkit/animkit.sh build all            # every project that has a story file
```

- It needs Python 3 and `ffmpeg`. The Python packages and the voice are kept in `~/.cache/videokit`. The narrator itself is in `voicekit`.
- Every sentence is voiced on its own, so the picture moves exactly with the words.
- The output on the page is copied from `docs/expected-output.txt`, and the build stops if the steps of the story and the output do not match.
- The sound files in `docs/audio/` are in git, so the narrator can be heard right after a download. Without them the page still plays, silently.
- The format of the story file is explained at the top of `tools/animkit/animkit/story.py`.

## The website

[jk-boot-up.github.io/aws](https://jk-boot-up.github.io/aws/) shows the files of the `main` branch. Its front page, `index.html`, is built from `README.md`, `LEARNING-PATH.md` and the READMEs of the projects:

```bash
python3 tools/sitekit/site.py          # after adding a project or changing its README
python3 tools/sitekit/site.py check    # is it up to date, is every project listed, and does each one name its limits?
```
