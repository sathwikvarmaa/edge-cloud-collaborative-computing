# iFogSim Integration with Edge Cloud Dashboard

## Overview
This project integrates **iFogSim** (a fog computing simulation toolkit) with the **Edge Cloud DGEM Dashboard** to provide realistic fog/edge/cloud computing simulation metrics.

## What is iFogSim?
iFogSim is a toolkit for modeling and simulation of resource management techniques in Internet of Things, Edge, and Fog Computing environments. It provides realistic metrics for:
- Fog devices and edge gateways
- Network latency at different hierarchy levels
- Energy consumption patterns
- Processing capabilities (MIPS)
- Resource allocation and placement

## Integration Features

### 1. Realistic Device Simulation
The integration provides realistic device profiles based on iFogSim standards:
- **Cloud Datacenter**: High processing power (44800 MIPS), high latency (100ms)
- **Proxy Server**: Medium processing (2800 MIPS), medium latency (50ms)
- **Edge Gateway**: Medium processing (2800 MIPS), low latency (2ms)
- **Fog Device**: Low processing (500 MIPS), minimal latency (1ms)

### 2. Enhanced DGEM Algorithm
The traditional DGEM algorithm is enhanced with:
- Multi-tier placement (fog, edge, proxy, cloud)
- Realistic network latency modeling
- Dynamic load balancing
- Energy-aware task allocation

### 3. New API Endpoints

#### `/api/simulate-ifogsim`
Run simulation with iFogSim realistic metrics
- Parameters:
  - `tasks`: Number of tasks (default: 100)
  - `useIFogSimMetrics`: Enable iFogSim metrics (default: true)
  
#### `/api/fog-topology`
Get fog computing topology information
- Returns device hierarchy and specifications

#### `/api/compare-algorithms`
Compare traditional DGEM vs iFogSim-enhanced performance
- Parameters:
  - `tasks`: Number of tasks (default: 100)

### 4. Enhanced Web Dashboard
New features in the web interface:
- **iFogSim Toggle**: Enable/disable iFogSim metrics
- **Run with iFogSim**: Execute iFogSim-enhanced simulation
- **Compare Algorithms**: Side-by-side comparison of traditional vs enhanced
- **Show Topology**: Visualize fog computing hierarchy
- **Extended Metrics**: Device load, processing delay, network delay

## How to Use

### 1. Build the Project
```bash
cd "c:\Major Project\edgecloud"
mvnw clean install
```

### 2. Run the Application
```bash
mvnw spring-boot:run
```

### 3. Access the Dashboard
Open your browser and navigate to:
```
http://localhost:8080
```

### 4. Using the Interface

#### Basic Simulation
1. Enter the number of tasks
2. Click "Run Simulation" for traditional DGEM
3. View results in the table and charts

#### iFogSim-Enhanced Simulation
1. Enter the number of tasks
2. Check "Use iFogSim Metrics"
3. Click "Run with iFogSim"
4. View enhanced metrics including device load and network delays

#### Compare Algorithms
1. Enter the number of tasks
2. Click "Compare Algorithms"
3. View side-by-side comparison of both approaches

#### View Topology
1. Click "Show Topology"
2. Explore the fog computing hierarchy from cloud to fog devices

## Technical Architecture

### Backend Services

#### `IFogSimService`
Wraps iFogSim functionality to provide:
- Device metrics simulation
- Task processing calculation
- Network latency modeling
- Optimal placement determination

#### `IFogSimIntegrationService`
Integrates DGEM with iFogSim:
- Combines algorithms
- Manages device loads
- Tracks performance metrics
- Provides comparison analytics

### Data Flow
```
User Input → Controller → Integration Service → iFogSim Service
                                ↓
                        Database Storage
                                ↓
                        Results Display
```

## Key Benefits

1. **Realistic Metrics**: Uses iFogSim's validated simulation parameters
2. **Multi-tier Support**: Supports fog, edge, proxy, and cloud tiers
3. **Dynamic Load Simulation**: Tracks device loads over time
4. **Energy Awareness**: Considers energy consumption in placement
5. **Latency Optimization**: Models realistic network delays

## Configuration

### Device Profiles
Device profiles can be customized in `IFogSimService.java`:
```java
deviceProfiles.put("cloud", new DeviceMetrics(
    mips, ram, upBw, downBw, latency, idlePower, busyPower
));
```

### Algorithm Thresholds
Placement thresholds can be adjusted in `IFogSimService.java`:
```java
boolean isLatencySensitive = task.getDeadline() < 300;
boolean isComputeIntensive = task.getSize() > 120;
```

## Future Enhancements

1. **Full iFogSim Integration**: Direct integration with iFogSim source code
2. **Mobility Support**: Add mobile device and migration management
3. **Microservices**: Support for microservice orchestration
4. **Clustering**: Implement distributed clustering algorithms
5. **Real Datasets**: Integration with real mobility datasets

## References

- iFogSim Repository: https://github.com/Cloudslab/iFogSim
- iFogSim Paper: Redowan Mahmud et al., "iFogSim2: An Extended iFogSim Simulator"
- CloudSim: https://github.com/Cloudslab/cloudsim

## Project Structure
```
edgecloud/
├── src/main/java/com/example/edgecloud/
│   ├── controller/
│   │   └── SimulationController.java (REST API endpoints)
│   ├── service/
│   │   ├── SimulatorService.java (Traditional DGEM)
│   │   ├── IFogSimService.java (iFogSim wrapper)
│   │   └── IFogSimIntegrationService.java (Integration layer)
│   ├── logic/
│   │   ├── DGEMAlgorithm.java
│   │   ├── EdgeServer.java
│   │   ├── CloudServer.java
│   │   └── IoTDevice.java
│   └── model/
│       ├── Task.java
│       └── ResultEntity.java
└── src/main/resources/
    └── static/
        ├── index.html (Enhanced UI)
        ├── script.js (iFogSim integration)
        └── style.css (Updated styles)
```

## Troubleshooting

### Database Connection Issues
Ensure MySQL is running and configured in `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/edgecloud
spring.datasource.username=root
spring.datasource.password=password
```

### Port Already in Use
Change the port in `application.properties`:
```properties
server.port=8081
```

## License
This project builds upon iFogSim, which is licensed under Apache 2.0 License.

## Contributors
- Edge Cloud Dashboard: Original DGEM implementation
- iFogSim: Cloudslab research group
- Integration: Combined functionality

## Contact
For issues or questions, please refer to the iFogSim repository or the Edge Cloud Dashboard documentation.
