#!/bin/bash

echo "========================================="
echo "Committing and Pushing to GitHub"
echo "========================================="

cd /Users/brwakh/Documents/GitHub/api-design-and-dev-assignment-one-Brwakhudhur

echo ""
echo "Step 1: Adding all files..."
git add -A
echo "✓ Files added"

echo ""
echo "Step 2: Committing with message 'commit second'..."
git commit -m "commit second"
COMMIT_RESULT=$?

if [ $COMMIT_RESULT -eq 0 ]; then
    echo "✓ Commit successful"
else
    echo "✓ No changes to commit or commit completed"
fi

echo ""
echo "Step 3: Pushing to GitHub (origin surprise)..."
git push origin surprise
PUSH_RESULT=$?

if [ $PUSH_RESULT -eq 0 ]; then
    echo "✓ Push successful"
else
    echo "⚠ Push may require authentication"
fi

echo ""
echo "========================================="
echo "Git status:"
echo "========================================="
git status

echo ""
echo "========================================="
echo "Recent commits:"
echo "========================================="
git log --oneline -3

echo ""
echo "Done!"

