#!/bin/bash

echo "🏈 Football Prediction System - Test Runner"
echo "==========================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Check prerequisites
echo "Checking prerequisites..."

# Check Java
if command -v java &> /dev/null; then
    JAVA_VERSION_OUTPUT=$(java -version 2>&1)
    JAVA_VERSION=$(echo "$JAVA_VERSION_OUTPUT" | awk -F '"' '/version/ {print $2}' | awk -F '.' '{print $1}')
    JAVA_VENDOR=$(echo "$JAVA_VERSION_OUTPUT" | grep -o "Oracle\|Java(TM)\|OpenJDK\|Eclipse Temurin\|Azul\|Amazon" | head -1)
    
    # Handle empty version
    if [ -z "$JAVA_VERSION" ]; then
        JAVA_VERSION=0
    fi
    
    if [ "$JAVA_VERSION" -ge 17 ]; then
        if [[ "$JAVA_VENDOR" == *"Oracle"* ]] || [[ "$JAVA_VENDOR" == *"Java(TM)"* ]]; then
            if [ "$JAVA_VERSION" -eq 21 ]; then
                print_status "Oracle Java $JAVA_VERSION LTS found ✨ (Perfect!)"
            else
                print_status "Oracle Java $JAVA_VERSION found ✨"
                if [ "$JAVA_VERSION" -lt 21 ]; then
                    print_warning "Consider upgrading to Oracle Java 21 LTS for best performance"
                fi
            fi
        else
            print_status "Java $JAVA_VERSION found ($JAVA_VENDOR)"
            print_warning "This project is optimized for Oracle Java 21 LTS"
        fi
    else
        print_warning "Java 21 LTS recommended, found Java $JAVA_VERSION"
    fi
else
    print_error "Java not found. Please install Oracle Java 21 LTS+"
    print_info "See oracle-java-setup.md for installation instructions"
    print_info ""
    print_info "Quick install options:"
    print_info "• macOS: brew install oracle-jdk21 (or download from Oracle)"
    print_info "• Linux: Download from Oracle and set JAVA_HOME"
    print_info "• Windows: Download installer from Oracle"
    exit 1
fi

# Check Maven
if command -v mvn &> /dev/null; then
    print_status "Maven found"
    MAVEN_CMD="mvn"
elif [ -f "./mvnw" ]; then
    print_status "Maven wrapper found"
    MAVEN_CMD="./mvnw"
    chmod +x ./mvnw
else
    print_error "Maven not found. Please install Maven or ensure mvnw is present"
    exit 1
fi

# Check Docker for Testcontainers
if command -v docker &> /dev/null; then
    if docker info &> /dev/null; then
        print_status "Docker is running"
    else
        print_warning "Docker found but not running. Repository tests may fail."
    fi
else
    print_warning "Docker not found. Repository tests will be skipped."
fi

echo ""
echo "Choose test type:"
echo "1. Run all tests"
echo "2. Run unit tests only"
echo "3. Run integration tests only"
echo "4. Run repository tests only"
echo "5. Run security tests only"
echo "6. Start application for manual testing"
echo "7. Run with coverage report"

read -p "Enter your choice (1-7): " choice

case $choice in
    1)
        echo "Running all tests..."
        $MAVEN_CMD test
        ;;
    2)
        echo "Running unit tests..."
        $MAVEN_CMD test -Dtest="*ServiceTest"
        ;;
    3)
        echo "Running integration tests..."
        $MAVEN_CMD test -Dtest="*IntegrationTest"
        ;;
    4)
        echo "Running repository tests..."
        $MAVEN_CMD test -Dtest="*RepositoryTest"
        ;;
    5)
        echo "Running security tests..."
        $MAVEN_CMD test -Dtest="*Security*Test,*JwtTokenProviderTest"
        ;;
    6)
        echo "Starting application..."
        echo "First, starting database with Docker Compose..."
        
        if command -v docker-compose &> /dev/null; then
            docker-compose up -d db
            echo "Waiting for database to start..."
            sleep 10
            
            echo "Starting application..."
            $MAVEN_CMD spring-boot:run -Dspring-boot.run.profiles=dev
        else
            print_warning "docker-compose not found. Please start PostgreSQL manually."
            echo "Or install Docker Compose and run: docker-compose up -d"
            echo ""
            echo "Then run: $MAVEN_CMD spring-boot:run -Dspring-boot.run.profiles=dev"
        fi
        ;;
    7)
        echo "Running tests with coverage..."
        $MAVEN_CMD clean test jacoco:report
        echo ""
        echo "Coverage report generated at: target/site/jacoco/index.html"
        ;;
    *)
        print_error "Invalid choice"
        exit 1
        ;;
esac

if [ $? -eq 0 ]; then
    print_status "Operation completed successfully!"
    
    if [ "$choice" -eq 6 ]; then
        echo ""
        echo "🌐 Application should be running at: http://localhost:8080"
        echo "📚 Swagger UI available at: http://localhost:8080/swagger-ui.html"
        echo "🏥 Health check: http://localhost:8080/api/health"
        echo ""
        echo "📖 See test-instructions.md for API testing examples"
    fi
else
    print_error "Operation failed!"
    exit 1
fi