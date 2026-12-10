# Team Contribution Guide

## Shared Interface

All sorting implementations must implement:

```java
public interface SortAlgorithm {
    void sort(int[] array);
}
```

Keep the interface method and public class names consistent across the project.

## Project Rules

- Keep Java class names and source file names in PascalCase.
- Keep method names in the camelCase style used by the original team files.
- Keep each class focused on one responsibility.
- Keep all Java source files in the project root and use the default package.
- Do not change the Fork/Join threshold behavior without running validation and benchmarks.

## Before Submitting Changes

1. Compile with `javac *.java`.
2. Run `java TestValidation`.
3. Run `java BenchmarkMain` when changing sorting or concurrency code.
4. Check that the README matches the implementation.
5. Commit only the files related to the change.
