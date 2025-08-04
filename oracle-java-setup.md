# Oracle Java Setup for Football Prediction System

This project has been configured to use **Oracle Java 21 LTS** (Long Term Support) instead of OpenJDK.

## Why Oracle Java 21 LTS?

- **Long Term Support**: Extended support until 2031
- **Production Ready**: Stable, mature version recommended for enterprise applications
- **Performance**: Optimized for production workloads
- **Spring Boot 3.x**: Fully compatible and optimized
- **Virtual Threads**: Project Loom support for high-concurrency applications

## Prerequisites

### 1. Install Oracle Java 21 LTS

#### Download and Install Oracle JDK 21 LTS
1. Visit [Oracle Java Downloads](https://www.oracle.com/java/technologies/downloads/)
2. Download Oracle JDK 21 LTS for your operating system
3. Install following Oracle's installation instructions
4. Set JAVA_HOME environment variable

#### macOS Installation
```bash
# After downloading the .dmg file and installing
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
echo 'export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home' >> ~/.zshrc
```

#### Linux Installation
```bash
# After downloading and extracting Oracle JDK
export JAVA_HOME=/usr/lib/jvm/jdk-21-oracle-x64
echo 'export JAVA_HOME=/usr/lib/jvm/jdk-21-oracle-x64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc
```

#### Windows Installation
1. Download Oracle JDK 21 LTS installer
2. Run installer as Administrator
3. Set JAVA_HOME in Environment Variables:
   - Variable: `JAVA_HOME`
   - Value: `C:\Program Files\Java\jdk-21`
4. Add to PATH: `%JAVA_HOME%\bin`

### 2. Verify Installation
```bash
java -version
# Should output something like:
# java version "21.0.1" 2023-10-17 LTS
# Java(TM) SE Runtime Environment (build 21.0.1+12-LTS-29)
# Java HotSpot(TM) 64-Bit Server VM (build 21.0.1+12-LTS-29, mixed mode, sharing)

javac -version
# Should output: javac 21.0.1
```

## Maven Configuration

The project is already configured for Oracle Java 21 LTS:
- **Java Version**: 21
- **Compiler Source/Target**: 21
- **LTS Features**: Enabled
- **Virtual Threads**: Available via preview features

## Docker Configuration

### Container Images Updated
- **Build Stage**: `container-registry.oracle.com/java/jdk:21-ol9`
- **Runtime Stage**: `container-registry.oracle.com/java/jre:21-ol9`

### Docker Hub Authentication (if needed)
Oracle container images may require authentication:

```bash
# Login to Oracle Container Registry
docker login container-registry.oracle.com
# Enter your Oracle account credentials
```

### Alternative Oracle Java Images
If you prefer different Oracle Java images:

```dockerfile
# Oracle Linux 8 based
FROM container-registry.oracle.com/java/jdk:21-ol8

# Oracle Linux 9 based (current choice)
FROM container-registry.oracle.com/java/jdk:21-ol9

# Distroless Oracle Java (smaller image)
FROM container-registry.oracle.com/java/jdk:21-distroless
```

## Building and Running

### Local Development
```bash
# Ensure Oracle Java is being used
mvn --version
# Should show Java version 21

# Compile and test
mvn clean compile
mvn test

# Run application
mvn spring-boot:run
```

### Docker Build
```bash
# Build with Oracle Java
docker build -t football-prediction:oracle-java .

# Run with Oracle Java
docker run -p 8080:8080 football-prediction:oracle-java
```

### Docker Compose
```bash
# Start all services with Oracle Java
docker-compose up -d

# Check logs
docker-compose logs football-api
```

## Oracle Java 21 LTS Benefits

### Performance Improvements
- **Project Loom**: Virtual threads (preview feature)
- **ZGC**: Production-ready low-latency garbage collector
- **GraalVM Integration**: Native compilation support
- **Flight Recorder**: Advanced profiling and monitoring
- **Parallel GC**: Enhanced garbage collection performance

### Enterprise Features
- **Oracle Support**: Commercial support available
- **Security Updates**: Regular security patches
- **Performance Tuning**: Oracle-specific optimizations
- **Mission Control**: Advanced monitoring tools

## Environment Variables

Set these for optimal Oracle Java performance:

```bash
# JVM Performance Tuning
export JAVA_OPTS="
-XX:+UseG1GC
-XX:+UseContainerSupport
-XX:MaxRAMPercentage=75.0
-XX:+UnlockExperimentalVMOptions
-XX:+UseTransparentHugePages
-Djava.security.egd=file:/dev/./urandom
"

# Oracle Java specific optimizations
export ORACLE_JAVA_OPTS="
-XX:+UnlockCommercialFeatures
-XX:+FlightRecorder
-XX:StartFlightRecording=duration=60s,filename=app.jfr
"
```

## Oracle Java Licensing

### Development Use
- **Free for development, testing, and personal use**
- No license required for non-production environments

### Production Use
- **Oracle JDK**: Requires Oracle Technology Network License
- **Alternative**: OpenJDK with Oracle support
- **Commercial Support**: Available through Oracle Java SE Support

### Deployment Considerations
```yaml
# For production deployment, consider:
production:
  java:
    vendor: "Oracle Corporation"
    version: "23"
    license: "Oracle Technology Network License"
    support: "Oracle Java SE Support (optional)"
```

## Troubleshooting

### Common Issues

#### 1. Wrong Java Version
```bash
# Check which Java is being used
which java
/usr/bin/java -version

# Update alternatives (Linux)
sudo update-alternatives --config java
```

#### 2. Maven Using Wrong Java
```bash
# Force Maven to use specific Java
export JAVA_HOME=/path/to/oracle/jdk-23
mvn clean compile
```

#### 3. Docker Build Issues
```bash
# Pull Oracle Java images manually
docker pull container-registry.oracle.com/java/jdk:23-ol9
docker pull container-registry.oracle.com/java/jre:23-ol9

# Build with no cache
docker build --no-cache -t football-prediction .
```

#### 4. Container Registry Authentication
```bash
# If you get "unauthorized" errors
docker login container-registry.oracle.com
# Use your Oracle account credentials
```

## Performance Monitoring

### Oracle Java Flight Recorder
```bash
# Enable JFR in production
-XX:+FlightRecorder
-XX:StartFlightRecording=duration=30s,filename=myapp.jfr

# Analyze with Java Mission Control (JMC)
jmc myapp.jfr
```

### Oracle Java Mission Control
Download from Oracle's website for advanced profiling and monitoring.

## Migration Notes

If migrating from OpenJDK:
1. ✅ All existing code should work unchanged
2. ✅ Dependencies remain the same
3. ✅ Spring Boot configuration unchanged
4. ✅ Performance may improve
5. ⚠️  Consider licensing for production use

## Support

For Oracle Java specific issues:
- **Documentation**: [Oracle Java Documentation](https://docs.oracle.com/en/java/)
- **Support**: Oracle Java SE Support (commercial)
- **Community**: Oracle Java Community Forums