# Quick Oracle Java 21 LTS Installation Guide

Since Java is not currently installed on your system, here's how to quickly get Oracle Java 21 LTS running:

## macOS Installation

### Option 1: Homebrew (Recommended)
```bash
# Install Homebrew if not already installed
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

# Install Oracle JDK 21
brew install oracle-jdk

# Verify installation
java -version
```

### Option 2: Direct Download
1. Visit [Oracle Java Downloads](https://www.oracle.com/java/technologies/downloads/#java21)
2. Download "macOS x64 Installer" (.dmg file)
3. Double-click the .dmg file and follow the installer
4. Set JAVA_HOME:
```bash
echo 'export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home' >> ~/.zshrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.zshrc
source ~/.zshrc
```

## Linux Installation

### Ubuntu/Debian
```bash
# Download Oracle JDK 21
wget https://download.oracle.com/java/21/latest/jdk-21_linux-x64_bin.tar.gz

# Extract
sudo mkdir -p /usr/lib/jvm
sudo tar -xzf jdk-21_linux-x64_bin.tar.gz -C /usr/lib/jvm/

# Set JAVA_HOME
echo 'export JAVA_HOME=/usr/lib/jvm/jdk-21-oracle-x64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc
source ~/.bashrc
```

### CentOS/RHEL/Rocky
```bash
# Download and install
sudo yum install -y wget
wget https://download.oracle.com/java/21/latest/jdk-21_linux-x64_bin.rpm
sudo rpm -ivh jdk-21_linux-x64_bin.rpm

# Java should be automatically configured
```

## Windows Installation

1. Visit [Oracle Java Downloads](https://www.oracle.com/java/technologies/downloads/#java21)
2. Download "Windows x64 Installer" (.exe file)
3. Run as Administrator
4. Set Environment Variables:
   - Open "Environment Variables" in System Properties
   - Add `JAVA_HOME` = `C:\Program Files\Java\jdk-21`
   - Add `%JAVA_HOME%\bin` to PATH

## Verification

After installation, verify with:
```bash
java -version
# Should show: java version "21.0.x" ... LTS

javac -version
# Should show: javac 21.0.x
```

## Quick Test

Once Java is installed, you can run the football prediction system:

```bash
# Navigate to the project directory
cd /Users/jbsalleh/dev/voiddeckfootball/backend/prediction

# Run the test script
./run-tests.sh

# Choose option 6 to start the application
```

## Alternative: Use Docker

If you prefer not to install Java locally, you can use Docker:

```bash
# Build and run with Docker
docker-compose up -d

# Check logs
docker-compose logs football-api
```

## Need Help?

- **Oracle Documentation**: [Java 21 Installation Guide](https://docs.oracle.com/en/java/javase/21/install/)
- **Project Documentation**: See `oracle-java-setup.md` for detailed setup
- **Test the System**: Run `./run-tests.sh` after installation