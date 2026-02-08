#!/bin/bash
# Test runner script for Chess application
# Runs all JUnit tests and reports results

echo "=================================="
echo "Running Chess Application Tests"
echo "=================================="
echo ""

# Set variables
CLASSPATH="target/classes:target/test-classes:${HOME}/.m2/repository/junit/junit/4.13.2/junit-4.13.2.jar"
TEST_CLASSES=(
    "com.bopersonal.BoardTest"
    "com.bopersonal.GameSessionTest"
    "com.bopersonal.MoveValidationTest"
    "com.bopersonal.HeadlessArchitectureTest"
)

# Compile tests first
echo "Compiling tests..."
javac -cp target/classes:${HOME}/.m2/repository/junit/junit/4.13.2/junit-4.13.2.jar \
      -d target/test-classes src/test/java/com/bopersonal/*.java 2>&1

if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo "Compilation successful!"
echo ""

# Run tests
PASSED=0
FAILED=0

for test_class in "${TEST_CLASSES[@]}"; do
    echo "Running $test_class..."
    java -cp "$CLASSPATH" org.junit.runner.JUnitCore "$test_class"
    
    if [ $? -eq 0 ]; then
        echo "✓ $test_class PASSED"
        ((PASSED++))
    else
        echo "✗ $test_class FAILED"
        ((FAILED++))
    fi
    echo ""
done

echo "=================================="
echo "Test Summary"
echo "=================================="
echo "Passed: $PASSED"
echo "Failed: $FAILED"
echo "=================================="

if [ $FAILED -gt 0 ]; then
    exit 1
fi

exit 0
