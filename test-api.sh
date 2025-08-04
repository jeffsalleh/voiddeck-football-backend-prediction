#!/bin/bash

# Football Prediction System - API Testing Script
echo "🏈 Football Prediction API Test Script"
echo "======================================"

BASE_URL="http://localhost:8080"
TOKEN=""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_test() {
    echo -e "${BLUE}🧪 Testing: $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

print_info() {
    echo -e "${YELLOW}ℹ️  $1${NC}"
}

# Test health endpoint
test_health() {
    print_test "Health endpoint"
    response=$(curl -s -w "%{http_code}" "$BASE_URL/api/health")
    http_code="${response: -3}"
    
    if [ "$http_code" -eq 200 ]; then
        print_success "Health check passed"
    else
        print_error "Health check failed (HTTP $http_code)"
        return 1
    fi
}

# Test user registration
test_registration() {
    print_test "User registration"
    
    # Generate random username to avoid conflicts
    username="testuser$(date +%s)"
    
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/auth/signup" \
        -H "Content-Type: application/json" \
        -d "{
            \"username\": \"$username\",
            \"email\": \"$username@example.com\",
            \"firstName\": \"Test\",
            \"lastName\": \"User\",
            \"password\": \"password123\"
        }")
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" -eq 201 ]; then
        TOKEN=$(echo "$body" | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)
        print_success "User registered successfully"
        print_info "Username: $username"
        print_info "Token obtained: ${TOKEN:0:20}..."
        export TEST_USERNAME="$username"
    else
        print_error "Registration failed (HTTP $http_code)"
        echo "$body"
        return 1
    fi
}

# Test login
test_login() {
    print_test "User login"
    
    if [ -z "$TEST_USERNAME" ]; then
        print_error "No test username available. Run registration test first."
        return 1
    fi
    
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/auth/signin" \
        -H "Content-Type: application/json" \
        -d "{
            \"username\": \"$TEST_USERNAME\",
            \"password\": \"password123\"
        }")
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" -eq 200 ]; then
        print_success "Login successful"
    else
        print_error "Login failed (HTTP $http_code)"
        echo "$body"
        return 1
    fi
}

# Test getting games
test_games() {
    print_test "Get games"
    
    response=$(curl -s -w "%{http_code}" "$BASE_URL/api/games")
    http_code="${response: -3}"
    
    if [ "$http_code" -eq 200 ]; then
        print_success "Games retrieved successfully"
        # Count games in response
        game_count=$(echo "${response%???}" | grep -o '"gameId"' | wc -l)
        print_info "Found $game_count games"
    else
        print_error "Failed to get games (HTTP $http_code)"
        return 1
    fi
}

# Test predictions (requires authentication)
test_predictions() {
    print_test "Get predictions (authenticated)"
    
    if [ -z "$TOKEN" ]; then
        print_error "No token available. Run registration test first."
        return 1
    fi
    
    response=$(curl -s -w "%{http_code}" "$BASE_URL/api/predictions" \
        -H "Authorization: Bearer $TOKEN")
    
    http_code="${response: -3}"
    
    if [ "$http_code" -eq 200 ]; then
        print_success "Predictions retrieved successfully"
    else
        print_error "Failed to get predictions (HTTP $http_code)"
        return 1
    fi
}

# Test submit prediction
test_submit_prediction() {
    print_test "Submit prediction"
    
    if [ -z "$TOKEN" ]; then
        print_error "No token available. Run registration test first."
        return 1
    fi
    
    # First get a game ID
    games_response=$(curl -s "$BASE_URL/api/games")
    game_id=$(echo "$games_response" | grep -o '"gameId":[0-9]*' | head -1 | cut -d':' -f2)
    
    if [ -z "$game_id" ]; then
        print_error "No games available for prediction"
        return 1
    fi
    
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/predictions" \
        -H "Content-Type: application/json" \
        -H "Authorization: Bearer $TOKEN" \
        -d "{
            \"gameId\": $game_id,
            \"predictedHomeScore\": 2,
            \"predictedAwayScore\": 1
        }")
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" -eq 201 ]; then
        print_success "Prediction submitted successfully"
        print_info "Game ID: $game_id"
    elif [ "$http_code" -eq 400 ]; then
        print_info "Prediction failed - likely deadline passed or duplicate prediction"
        echo "$body"
    else
        print_error "Failed to submit prediction (HTTP $http_code)"
        echo "$body"
        return 1
    fi
}

# Test unauthorized access
test_unauthorized() {
    print_test "Unauthorized access (should fail)"
    
    response=$(curl -s -w "%{http_code}" "$BASE_URL/api/predictions")
    http_code="${response: -3}"
    
    if [ "$http_code" -eq 401 ]; then
        print_success "Correctly rejected unauthorized request"
    else
        print_error "Security issue: unauthorized request was not rejected (HTTP $http_code)"
        return 1
    fi
}

# Check if server is running
check_server() {
    print_test "Checking if server is running"
    
    if curl -s --connect-timeout 5 "$BASE_URL/api/health" > /dev/null; then
        print_success "Server is running"
        return 0
    else
        print_error "Server is not running at $BASE_URL"
        print_info "Please start the server first:"
        print_info "  ./run-tests.sh (option 6)"
        print_info "  or: mvn spring-boot:run"
        return 1
    fi
}

# Main test execution
main() {
    echo "Starting API tests..."
    echo ""
    
    # Check if server is running first
    if ! check_server; then
        exit 1
    fi
    
    echo ""
    
    # Run tests
    tests=(
        test_health
        test_unauthorized
        test_registration
        test_login
        test_games
        test_predictions
        test_submit_prediction
    )
    
    passed=0
    total=${#tests[@]}
    
    for test in "${tests[@]}"; do
        echo ""
        if $test; then
            ((passed++))
        fi
        sleep 1
    done
    
    echo ""
    echo "======================================"
    echo -e "Test Results: ${GREEN}$passed${NC}/${total} passed"
    
    if [ $passed -eq $total ]; then
        print_success "All tests passed! 🎉"
        exit 0
    else
        print_error "Some tests failed"
        exit 1
    fi
}

# Run main function
main "$@"