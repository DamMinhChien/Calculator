#!/usr/bin/env bash
# Phát hành: kiểm tra, nâng phiên bản, chạy detekt + test + build, commit, đẩy dev, merge vào main, đánh tag vX.Y.Z.
# Dùng:  bash scripts/release.sh <X.Y.Z> [--dry-run]
# Bằng phiên bản hiện tại (bản đầu tiên) thì không nâng, chỉ đánh tag.
set -euo pipefail
cd "$(dirname "$0")/.."
die() { echo "LỖI: $*" >&2; exit 1; }

VERSION="${1:-}"
DRY_RUN="${2:-}"
TOML=gradle/libs.versions.toml
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || die "Cần phiên bản dạng X.Y.Z"
TAG="v$VERSION"
CUR_NAME=$(sed -nE 's/^android-versionName = "([^"]*)".*/\1/p' "$TOML")
CUR_CODE=$(sed -nE 's/^android-versionCode = "([^"]*)".*/\1/p' "$TOML")

[ "$(git branch --show-current)" = dev ] || die "Phải đang ở nhánh dev"
[ -z "$(git status --porcelain)" ] || die "Còn thay đổi chưa commit"
[ "$(printf '%s\n%s\n' "$CUR_NAME" "$VERSION" | sort -V | tail -n1)" = "$VERSION" ] || die "Phiên bản $VERSION nhỏ hơn bản hiện tại $CUR_NAME"
git fetch -q origin
git rev-parse -q --verify "refs/tags/$TAG" >/dev/null && die "Tag $TAG đã có"
[ -z "$(git ls-remote --tags origin "refs/tags/$TAG")" ] || die "Tag $TAG đã có trên GitHub"
[ "$(git rev-list --count dev..origin/dev)" = 0 ] || die "dev đang thiếu commit của origin/dev"
gh secret list | grep -q '^KEYSTORE_BASE64' || die "Chưa có secret ký APK, chạy scripts/tao-khoa-ky.ps1 trước"
echo "==> $CUR_NAME -> $VERSION, tag $TAG"
[ "$DRY_RUN" = --dry-run ] && exit 0

if [ "$VERSION" != "$CUR_NAME" ]; then
  sed -i -E "s/^(android-versionName = \")[^\"]*(\")/\1$VERSION\2/; s/^(android-versionCode = \")[^\"]*(\")/\1$((CUR_CODE + 1))\2/" "$TOML"
fi
./gradlew detekt :core:test :androidApp:testDebugUnitTest :androidApp:assembleDebug
[ -z "$(git status --porcelain)" ] || git commit -qam "chore: nâng phiên bản lên $VERSION"

trap 'git checkout -q dev 2>/dev/null || true' EXIT
git push -q origin dev
git checkout -q main
git merge -q --ff-only origin/main
git merge -q --no-ff dev -m "merge: phát hành $TAG"
git push -q origin main
git tag -a "$TAG" -m "$TAG"
git push -q origin "$TAG"
echo "==> Workflow Release đang chạy: https://github.com/DamMinhChien/Calculator/actions/workflows/release.yml"
