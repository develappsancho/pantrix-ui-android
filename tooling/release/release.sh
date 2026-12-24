#!/usr/bin/env bash
# Releases Pantrix UI Android from this machine, through its own repository on GitHub, develappsancho/pantrix-ui-android
# (docs/guide/publishing/PUBLISHING_GUIDE.md).
#
#   tooling/release/release.sh prepare <version>
#       Changes the version in the repository's files to the release's, for the owner to read, commit, tag and push.
#   tooling/release/release.sh publish <version> [--dry-run] [--only <parts>]
#       Checks and builds everything, then sends it out: the packages to GitHub Packages and to the Maven repository on
#       the repository's GitHub Pages, which is read without a token, and a release with its notes, the demo's APK, the
#       MCP server's jar and the skill.
#       --dry-run         checks and builds all of it and sends nothing: the packages go to a Maven repository under
#                         build/release, and what would be sent is printed.
#       --only <parts>    packages, pages and release, parted by commas: all of them unless told.
#   tooling/release/release.sh next <version>-SNAPSHOT
#       Changes the version to the next one being built, after a release, for the owner to commit.
#
# The owner commits, tags and pushes the sources: this script never writes to their git. What it pushes itself is the
# branch gh-pages, from a clone of its own under build/release.
set -euo pipefail

OWNER="develappsancho"
REPO="$OWNER/pantrix-ui-android"
PAGES_URL="https://$OWNER.github.io/pantrix-ui-android"

root="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$root"

step() { printf '\n== %s\n' "$*"; }
fail() { printf 'release.sh: %s\n' "$*" >&2; exit 1; }
gradle() { ./gradlew --console=plain -q "$@"; }

# What a dry run would send out is printed instead of sent.
dry_run=false
send() {
    if $dry_run; then printf '   would run: %s\n' "$*"; else "$@"; fi
}

# What a release cannot go out with stops it, and a dry run says it and goes on.
needs() {
    if $dry_run; then printf '   a release would stop here: %s\n' "$*"; else fail "$*"; fi
}

# GitHub is asked as gh's active account, or as the repository's owner where that account may not write to it and gh is
# signed in to the owner's too. The active account stays the one it is, and the token is handed to these commands alone.
owner_token=""
gh() { if [[ -n "$owner_token" ]]; then GH_TOKEN="$owner_token" command gh "$@"; else command gh "$@"; fi; }
git_push() {
    local helper='credential.helper=!gh auth git-credential'
    if [[ -n "$owner_token" ]]; then
        GH_TOKEN="$owner_token" git -c credential.helper= -c "$helper" push "$@"
    else
        git push "$@"
    fi
}
may_write() { [[ "$(gh api "repos/$REPO" --jq .permissions.push 2>/dev/null || true)" == "true" ]]; }
find_the_account() {
    may_write && return 0
    owner_token="$(command gh auth token --user "$OWNER" 2>/dev/null || true)"
    if [[ -n "$owner_token" ]] && may_write; then
        echo "GitHub is written to as $OWNER: gh's active account may not write to $REPO."
    else
        owner_token=""
        return 1
    fi
}

version_in_files() { sed -n 's/^version=//p' version.properties; }

# A Gradle property is given in the user's own gradle.properties or in the environment. Its value is not read out.
has_property() {
    local variable="ORG_GRADLE_PROJECT_$1"
    [[ -n "${!variable:-}" ]] || grep -Eq "^[[:space:]]*$1[[:space:]]*=[[:space:]]*[^[:space:]]" \
        "${GRADLE_USER_HOME:-$HOME/.gradle}/gradle.properties" 2>/dev/null
}

prepare() {
    local version="$1"
    [[ "$version" != *-SNAPSHOT ]] || fail "a release's version does not end in -SNAPSHOT: $version"
    gradle changeVersion "-Ppantrix.release.to=$version"
    step "For the owner"
    echo "Read the changelogs' lines of $version and the README's table of versions, then commit, tag and push:"
    echo "  [RELEASE][Prepare $version]"
    echo "  git tag v$version && git push origin main v$version"
}

next() {
    local version="$1"
    [[ "$version" == *-SNAPSHOT ]] || fail "the next version being built ends in -SNAPSHOT: $version"
    gradle changeVersion "-Ppantrix.release.to=$version"
    step "For the owner"
    echo "Commit: [RELEASE][Begin $version]"
}

publish() {
    local version="$1"; shift
    local parts="packages,pages,release"
    while [[ $# -gt 0 ]]; do
        case "$1" in
            --dry-run) dry_run=true ;;
            --only) parts="${2:?--only takes parts}"; shift ;;
            *) fail "unknown option: $1" ;;
        esac
        shift
    done
    wants() { [[ ",$parts," == *",$1,"* ]]; }
    local tag="v$version"
    local out="$root/build/release/$version"
    local assets="$out/assets"

    step "What the release needs"
    [[ "$version" != *-SNAPSHOT ]] || fail "a release's version does not end in -SNAPSHOT: $version"
    [[ "$(version_in_files)" == "$version" ]] ||
        fail "version.properties says $(version_in_files): run 'release.sh prepare $version' and commit it first"
    [[ -z "$(git status --porcelain)" ]] || needs "the working tree has changes, and a release is built from a commit"
    [[ "$(git rev-parse -q --verify "refs/tags/$tag^{commit}" || true)" == "$(git rev-parse HEAD)" ]] ||
        needs "the tag $tag is not on this commit"
    command -v gh >/dev/null || fail "gh, GitHub's command line, is not installed"
    gh auth status >/dev/null 2>&1 || fail "gh is not signed in: gh auth login"
    if ! find_the_account; then
        needs "gh's account may not write to $REPO, or the repository is not there"
    elif [[ "$(gh api "repos/$REPO/commits/$tag" --jq .sha 2>/dev/null || true)" != "$(git rev-parse HEAD)" ]]; then
        needs "the tag $tag is not pushed to $REPO"
    fi
    if wants packages && [[ -z "$owner_token" ]]; then
        has_property GitHubPackagesUsername && has_property GitHubPackagesPassword ||
            needs "GitHub Packages' token is not in ~/.gradle/gradle.properties (GitHubPackagesUsername, …Password)"
    fi

    step "The checks: the build with its tests, the sizes, the coverage and the comparison with the other library"
    gradle build checkBundleSize :koverVerify -Ppantrix.cmp.required=true

    if wants packages; then
        step "The packages"
        if $dry_run; then
            rm -rf "$out/maven"
            gradle publishToMavenLocal "-Dmaven.repo.local=$out/maven"
            echo "Written to $out/maven, as GitHub Packages would get them."
        else
            if [[ -n "$owner_token" ]]; then
                export ORG_GRADLE_PROJECT_GitHubPackagesUsername="$OWNER"
                export ORG_GRADLE_PROJECT_GitHubPackagesPassword="$owner_token"
            fi
            gradle publishAllPublicationsToGitHubPackagesRepository
            unset ORG_GRADLE_PROJECT_GitHubPackagesUsername ORG_GRADLE_PROJECT_GitHubPackagesPassword
        fi
    fi

    if wants pages; then
        step "The Maven repository on GitHub Pages"
        local pages="$out/pages"
        rm -rf "$pages"
        # The branch keeps every version: this one is added to it. A first release starts it.
        if git ls-remote --exit-code --heads "https://github.com/$REPO.git" gh-pages >/dev/null 2>&1; then
            git clone --quiet --depth 1 --branch gh-pages "https://github.com/$REPO.git" "$pages"
        else
            git init --quiet -b gh-pages "$pages"
            git -C "$pages" remote add origin "https://github.com/$REPO.git"
        fi
        [[ ! -e "$pages/maven/com/pantrixui/android/components/$version" ]] ||
            fail "$version is on GitHub Pages already: a version that is out is not written again"
        # The MCP server is no package of an app's: its jar goes out with the release.
        gradle publishAllPublicationsToPagesRepository "-Ppantrix.release.pages=$pages/maven" \
            -x :ai:mcp:publishAllPublicationsToPagesRepository
        # GitHub's Jekyll would leave files out of what it serves.
        touch "$pages/.nojekyll"
        cp tooling/release/pages/index.html "$pages/index.html"
        (
            cd "$pages"
            git add -A
            git commit --quiet -m "[RELEASE][Add $version to the Maven repository]"
            send git_push --quiet origin gh-pages
        )
        du -sh "$pages/maven" | awk '{ print "   the repository holds " $1 }'
        if ! gh api "repos/$REPO/pages" >/dev/null 2>&1; then
            send gh api -X POST "repos/$REPO/pages" -f "source[branch]=gh-pages" -f "source[path]=/"
        fi
    fi

    if wants release; then
        step "The release's files"
        rm -rf "$assets"
        mkdir -p "$assets"
        gradle releaseNotes :ai:mcp:allJar :app:assembleRelease
        local apk="app/build/outputs/apk/release/app-release.apk"
        if [[ -f "$apk" ]]; then
            cp "$apk" "$assets/PantrixUI-Android-$version.apk"
        else
            needs "the demo's APK is unsigned: its key is not in local.properties (storeFile, storePassword, …)"
        fi
        local jar="ai/mcp/build/libs/mcp-$version-all.jar"
        cp "$jar" "$assets/"
        # Unzipped into an assistant's folder of skills, it is the folder pantrix-ui-android.
        rm -rf "$out/skill"
        java -jar "$jar" skill "$out/skill" >/dev/null
        (cd "$out/skill" && zip -qrX "$assets/pantrix-ui-android-skill-$version.zip" pantrix-ui-android)
        ls -l "$assets" | awk 'NR > 1 { printf "   %s  %.1f MB\n", $9, $5 / 1048576 }'

        step "The release $tag"
        local prerelease=()
        [[ "$version" == *-* ]] && prerelease=(--prerelease)
        if ! $dry_run && gh release view "$tag" -R "$REPO" >/dev/null 2>&1; then
            gh release edit "$tag" -R "$REPO" --notes-file build/release/RELEASE_NOTES.md
            gh release upload "$tag" -R "$REPO" --clobber "$assets"/*
        else
            send gh release create "$tag" -R "$REPO" --verify-tag --title "Pantrix UI Android $version" \
                --notes-file build/release/RELEASE_NOTES.md ${prerelease[@]+"${prerelease[@]}"} "$assets"/*
        fi
    fi

    step "Done"
    if $dry_run; then
        echo "Nothing was sent."
    else
        echo "https://github.com/$REPO/releases/tag/$tag"
        echo "$PAGES_URL (GitHub takes a minute or two to serve a new version)"
    fi
}

command="${1:-}"
version="${2:-}"
[[ -n "$command" && -n "$version" ]] || fail "prepare, publish or next, and a version: see the head of this file"
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.-]+)?$ ]] || fail "not a version: $version"
shift 2
case "$command" in
    prepare) prepare "$version" ;;
    publish) publish "$version" "$@" ;;
    next) next "$version" ;;
    *) fail "unknown command: $command" ;;
esac
