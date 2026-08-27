#!/bin/bash
set -e
cd "$(dirname "$0")"

if ! command -v gh >/dev/null 2>&1; then
  echo "请先安装 GitHub CLI: brew install gh"
  exit 1
fi

if ! gh auth status >/dev/null 2>&1; then
  echo "请先在浏览器完成 GitHub 登录..."
  gh auth login --hostname github.com --git-protocol https --web
fi

git remote set-url origin https://github.com/lijiandong497/foodmail.git
git push -u origin main --force
echo "推送完成: https://github.com/lijiandong497/foodmail"
