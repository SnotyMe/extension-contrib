#!/bin/bash

set -euo pipefail

while [[ $# -gt 0 ]]; do
  case $1 in
    -e|--extension)
      extension="$2"
      shift # past argument
      shift # past value
      ;;
    -s|--scope)
      scope="$2"
      shift # past argument
      shift # past value
      ;;
    -p|--previous)
      previous_version="$2"
      shift # past argument
      shift # past value
      ;;
    -n|--new)
      new_version="$2"
      shift # past argument
      shift # past value
      ;;
    *)
      echo "Unknown option $1"
      exit 1
      ;;
  esac
done

context_file="context.local.json"

# read by Git Cliff
GITHUB_REPO="$(
  git remote get-url origin |
    sed -E 's#^(https?://|git@)[^/:]+[/:]##; s#\.git$##'
)"
export GITHUB_REPO

cliff_args=("${extension}_$previous_version..${extension}_$new_version" --tag "$new_version" --use-branch-tags)
git-cliff --context -o "$context_file" "${cliff_args[@]}"
new_context="$(jq '.[].extra.scope = "'"$scope"'"' "$context_file")"
echo "$new_context" > "$context_file"
cliff_args=(--from-context "$context_file")

git-cliff "${cliff_args[@]}"

[ -f "$context_file" ] && rm "$context_file"
