# Contributing and Team Integration

This guide describes the expected workflow for contributing to the Parallel Processing Merge Sort project.

## Before starting

- Install JDK 8 or later.
- Clone the repository and create a feature branch.
- Read the root README and agree on the shared `SortAlgorithm` interface before changing implementation code.

## Shared contract

```java
public interface SortAlgorithm {
    void sort(int[] array);
}
```

Keep implementation classes compatible with this method so that validation and benchmarking can accept either algorithm.

## Suggested workflow

1. Pull the latest changes from `main`.
2. Create a focused branch, for example `feature/parallel-merge-sort`.
3. Implement only the component assigned to you.
4. Compile all Java files from the repository root using `javac *.java`.
5. Run `java TestValidation` and confirm all cases pass.
6. Review the diff, commit with a descriptive message, and open a pull request to `main`.

## Integration rules

- Keep the existing class and method names unless the team agrees on an interface change.
- Keep all source files in the same package. The current code uses the default package.
- Do not commit generated `.class` files.
- Do not overwrite another member's work; coordinate edits to shared files.
- Include the command used to verify your change in the pull request description.

## Review checklist

- [ ] The project compiles with `javac *.java`.
- [ ] The implementation follows the `SortAlgorithm` contract.
- [ ] `java TestValidation` passes.
- [ ] No unrelated files or generated build output are included.
- [ ] README or comments are updated when behavior or usage changes.
