# 🌐 Visual Traceroute Java

## 📌 Overview

**Visual Traceroute Java** is a networking-based application that traces the path of packets from a source machine to a destination host and visualizes the route on a geographic map. Unlike traditional traceroute tools that provide textual outputs, this project enhances interpretability by representing network hops visually.

---

## 🎯 Objective

To improve the understanding of network routing paths by combining traceroute functionality with geographic visualization, enabling users to analyze packet traversal in a more intuitive way.

---

## 🚀 Key Features

* Perform traceroute to any IP address or domain
* Identify intermediate network hops
* Map each hop to its approximate geographic location
* Visual representation of routing paths using connected nodes
* Lightweight Java-based implementation

---

## ⚙️ How It Works

1. The application sends packets with increasing **TTL (Time To Live)** values.
2. Each router along the path returns a response when the TTL expires.
3. The system records each intermediate hop (IP address).
4. IP addresses are mapped to approximate geographic coordinates using geolocation techniques.
5. The hops are plotted on a map and connected to visualize the full network path.

---

## 🛠️ Tech Stack

* **Programming Language:** Java
* **Build Tool:** Maven
* **Core Concepts:**

  * Computer Networks (Traceroute, TTL, ICMP)
  * IP Geolocation
  * Data Visualization

---

## 📂 Project Structure

```bash
VisualTracerouteJava/
│── src/main/        # Core application source code
│── pom.xml          # Maven configuration file
│── .gitignore       # Ignored files
```

---

## ▶️ Getting Started

### Prerequisites

* Java JDK (8 or above)
* Apache Maven

### Installation & Execution

```bash
# Clone the repository
git clone https://github.com/your-username/VisualTracerouteJava.git

# Navigate to project directory
cd VisualTracerouteJava

# Build the project
mvn clean install

# Run the application
mvn exec:java
```

---

## 📊 Output

The application:

* Displays multiple network hops between source and destination
* Maps each hop geographically
* Connects nodes visually to represent the routing path

---

## ⚠️ Limitations

* IP geolocation may not always be accurate
* Some routers may block ICMP requests
* Network latency and firewall restrictions can affect results

---

## 🔮 Future Enhancements

* Interactive UI with zoom and filtering options
* Real-time traceroute monitoring
* Improved geolocation accuracy using advanced APIs
* Export results as reports or visual snapshots

---

## 📚 Learning Outcomes

* Practical understanding of traceroute mechanisms
* Hands-on experience with networking protocols
* Integration of backend logic with visualization
* Problem-solving in real-world network scenarios

---

## 👩‍💻 Author

**Harshitha S**
B.E Computer Science and Engineering

---

## 📄 License

This project is open-source and available under the MIT License.

[![Java](https://img.shields.io/badge/Java-17-orange)]()
[![License](https://img.shields.io/github/license/S-Harshitha006/VisualTracerouteJava)]()
[![Last Commit](https://img.shields.io/github/last-commit/S-Harshitha006/VisualTracerouteJava)]()
[![Stars](https://img.shields.io/github/stars/S-Harshitha006/VisualTracerouteJava)]()
