"""更新 Markdown 开头的 Last Modified 标记。

只处理前 10 行内含有以下标记的文件（不区分大小写），哈希和链接的原内容不限：

> [!note]
>
> Last Modified in [`xxxxxxx`](https://github.com/xxxxxxx)
"""

import os
import re
import subprocess
from pathlib import Path

HEAD_LINES = 10
NOTE = re.compile(
    rb"^(>[ \t]*\[!note\][ \t]*\r?\n>[ \t]*\r?\n>[ \t]*Last Modified in[ \t]*)"
    rb"\[`[^`\r\n]*`\]\(https?://github\.com/[^)\s]*\)([ \t]*(?:\r?\n|\Z))",
    re.IGNORECASE | re.MULTILINE,
)


def git(*args):
    return subprocess.run(("git", *args), check=True, capture_output=True).stdout


def find(data):
    match = NOTE.search(data)
    if match and data.count(b"\n", 0, match.start()) + 3 <= HEAD_LINES:
        return match
    return None


def body(commit, path):
    """返回某次提交中去掉标记后的正文；文件不存在时返回 None。"""
    result = subprocess.run(("git", "show", f"{commit}:{path}"), capture_output=True)
    if result.returncode:
        return None
    data = result.stdout
    match = find(data)
    if match:
        rest = re.sub(rb"\A\r?\n", b"", data[match.end():])
        data = data[:match.start()] + rest
    return data


def last_change(path):
    """返回最近一次改动正文的提交，跳过只改了标记的提交。"""
    for line in git("log", "--format=%H %P", "--", path).decode().splitlines():
        commit, *parents = line.split()
        current = body(commit, path)
        if all(body(parent, path) != current for parent in parents):
            return commit
    return None


def main():
    server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    base = f"{server}/{os.environ['GITHUB_REPOSITORY']}/commit"
    for path in git("ls-files", "-z").decode().split("\0"):
        file = Path(path)
        if file.suffix.lower() != ".md" or file.is_symlink():
            continue
        data = file.read_bytes()
        match = find(data)
        commit = match and last_change(path)
        if not commit:
            continue
        link = f"[`{commit[:7]}`]({base}/{commit})".encode()
        updated = data[:match.start()] + match[1] + link + match[2] + data[match.end():]
        if updated != data:
            file.write_bytes(updated)
            print(f"{path}: {commit[:7]}")


if __name__ == "__main__":
    main()
