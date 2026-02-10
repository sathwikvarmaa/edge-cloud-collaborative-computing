let chartInstance = null;
let energyChartInstance = null;
let networkCanvas, networkCtx;
let animationQueue = [];
let canvasScale = 1;

// WAN Mesh Network topology - Cloud in center, Edge nodes distributed around (base positions)
const baseCloudPos = { x: 800, y: 400 };
const baseEdgePositions = [
    { x: 200, y: 200, id: 1 },
    { x: 500, y: 100, id: 2 },
    { x: 1000, y: 80, id: 3 },
    { x: 1350, y: 200, id: 4 },
    { x: 1450, y: 550, id: 5 },
    { x: 1000, y: 750, id: 6 },
    { x: 300, y: 650, id: 7 }
];

// Scaled positions (will be calculated)
let cloudPos = { ...baseCloudPos };
let edgePositions = baseEdgePositions.map(e => ({ ...e }));

// Initialize network canvas and event listeners
window.addEventListener('load', () => {
    console.log('Page loaded, initializing...');
    
    // Setup button event listeners
    const runBtn = document.getElementById("runBtn");
    const runIFogSimBtn = document.getElementById("runIFogSimBtn");
    const compareBtn = document.getElementById("compareBtn");
    const loadBtn = document.getElementById("loadBtn");
    
    console.log('Buttons found:', { runBtn, runIFogSimBtn, compareBtn, loadBtn });
    
    if (runBtn) runBtn.addEventListener("click", runSimulation);
    if (runIFogSimBtn) runIFogSimBtn.addEventListener("click", runIFogSimSimulation);
    if (compareBtn) compareBtn.addEventListener("click", compareAlgorithms);
    if (loadBtn) loadBtn.addEventListener("click", loadStoredResults);
    
    console.log('Event listeners attached');
    
    // Setup canvas
    networkCanvas = document.getElementById('networkCanvas');
    if (!networkCanvas) {
        console.error('Canvas not found!');
        return;
    }
    console.log('Canvas found:', networkCanvas);
    networkCtx = networkCanvas.getContext('2d');
    resizeCanvas();
    drawNetwork();
    startAnimationLoop();
    console.log('Canvas initialized');
});

// Handle window resize
window.addEventListener('resize', () => {
    resizeCanvas();
    drawNetwork();
});

function resizeCanvas() {
    const container = networkCanvas.parentElement;
    const containerWidth = container.clientWidth - 40; // Account for padding
    const baseWidth = 1600;
    const baseHeight = 800;
    const aspectRatio = baseHeight / baseWidth;
    
    // Calculate new dimensions
    let newWidth = Math.min(containerWidth, baseWidth);
    let newHeight = newWidth * aspectRatio;
    
    // Set canvas size
    networkCanvas.width = newWidth;
    networkCanvas.height = newHeight;
    
    // Calculate scale factor
    canvasScale = newWidth / baseWidth;
    
    // Scale positions
    cloudPos = {
        x: baseCloudPos.x * canvasScale,
        y: baseCloudPos.y * canvasScale
    };
    
    edgePositions = baseEdgePositions.map(e => ({
        x: e.x * canvasScale,
        y: e.y * canvasScale,
        id: e.id
    }));
}

function drawNetwork() {
    if (!networkCtx) return;
    
    networkCtx.clearRect(0, 0, networkCanvas.width, networkCanvas.height);
    
    // Adjust line widths and sizes based on scale
    const lineWidth = Math.max(1, 2 * canvasScale);
    const cloudRadius = 90 * canvasScale;
    const edgeRadius = 50 * canvasScale;
    const fontSize = Math.max(10, 20 * canvasScale);
    const edgeFontSize = Math.max(8, 12 * canvasScale);
    
    // Draw mesh connections between edge nodes
    networkCtx.strokeStyle = 'rgba(100, 150, 255, 0.15)';
    networkCtx.lineWidth = lineWidth;
    for (let i = 0; i < edgePositions.length; i++) {
        for (let j = i + 1; j < edgePositions.length; j++) {
            const e1 = edgePositions[i];
            const e2 = edgePositions[j];
            const dist = Math.sqrt(Math.pow(e2.x - e1.x, 2) + Math.pow(e2.y - e1.y, 2));
            if (dist < 600 * canvasScale) { // Scale distance threshold
                networkCtx.beginPath();
                networkCtx.moveTo(e1.x, e1.y);
                networkCtx.lineTo(e2.x, e2.y);
                networkCtx.stroke();
            }
        }
    }
    
    // Draw connections from edges to cloud
    networkCtx.strokeStyle = 'rgba(255, 100, 100, 0.2)';
    networkCtx.lineWidth = Math.max(2, 3 * canvasScale);
    edgePositions.forEach(edge => {
        networkCtx.beginPath();
        networkCtx.moveTo(edge.x, edge.y);
        networkCtx.lineTo(cloudPos.x, cloudPos.y);
        networkCtx.stroke();
    });
    
    // Draw large cloud server in center
    networkCtx.fillStyle = 'rgba(255, 107, 107, 0.8)';
    networkCtx.beginPath();
    networkCtx.arc(cloudPos.x, cloudPos.y, cloudRadius, 0, Math.PI * 2);
    networkCtx.fill();
    networkCtx.strokeStyle = '#fff';
    networkCtx.lineWidth = Math.max(2, 4 * canvasScale);
    networkCtx.stroke();
    
    networkCtx.fillStyle = '#fff';
    networkCtx.font = `bold ${fontSize}px Roboto`;
    networkCtx.textAlign = 'center';
    networkCtx.fillText('CLOUD', cloudPos.x, cloudPos.y - 10 * canvasScale);
    networkCtx.fillText('SERVERS', cloudPos.x, cloudPos.y + 20 * canvasScale);
    
    // Draw edge servers
    edgePositions.forEach((edge, idx) => {
        networkCtx.fillStyle = 'rgba(81, 207, 102, 0.8)';
        networkCtx.beginPath();
        networkCtx.arc(edge.x, edge.y, edgeRadius, 0, Math.PI * 2);
        networkCtx.fill();
        networkCtx.strokeStyle = '#fff';
        networkCtx.lineWidth = Math.max(2, 3 * canvasScale);
        networkCtx.stroke();
        
        networkCtx.fillStyle = '#fff';
        networkCtx.font = `bold ${edgeFontSize}px Roboto`;
        networkCtx.textAlign = 'center';
        networkCtx.fillText(`EDGE`, edge.x, edge.y - 5 * canvasScale);
        networkCtx.fillText(`${edge.id}`, edge.x, edge.y + 10 * canvasScale);
    });
}

function animateRequest(fromPos, toPos, type) {
    animationQueue.push({ fromPos, toPos, type, progress: 0 });
}

function startAnimationLoop() {
    function animate() {
        drawNetwork();
        
        // Update and draw all active animations
        animationQueue = animationQueue.filter(anim => {
            anim.progress += 0.03;
            
            if (anim.progress < 1) {
                const x = anim.fromPos.x + (anim.toPos.x - anim.fromPos.x) * anim.progress;
                const y = anim.fromPos.y + (anim.toPos.y - anim.fromPos.y) * anim.progress;
                
                // Draw moving request (scale dot size)
                const dotRadius = Math.max(4, 8 * canvasScale);
                networkCtx.fillStyle = anim.type === 'Type1' ? '#ffd93d' : '#74c0fc';
                networkCtx.beginPath();
                networkCtx.arc(x, y, dotRadius, 0, Math.PI * 2);
                networkCtx.fill();
                networkCtx.strokeStyle = '#fff';
                networkCtx.lineWidth = Math.max(1, 2 * canvasScale);
                networkCtx.stroke();
                
                return true; // Keep in queue
            }
            return false; // Remove from queue
        });
        
        requestAnimationFrame(animate);
    }
    animate();
}

async function runSimulation() {
    try {
        console.log('Run Simulation clicked');
        const tasks = parseInt(document.getElementById("taskCount").value) || 50;
        console.log('Tasks:', tasks);
        setSummary("Running DGEM simulation with " + tasks + " tasks...");
        resetStats();
        
        console.log('Fetching data from API...');
        const resp = await fetch(`/api/simulate?tasks=${tasks}`);
        if (!resp.ok) {
            setSummary("Error running simulation: " + resp.statusText);
            console.error('API Error:', resp.statusText);
            return;
        }
        const data = await resp.json();
        console.log('Received data:', data);
        
        // Update load bars for 7 edge servers
        if (data.edgeLoads) {
            for (let i = 0; i < 7; i++) {
                updateLoadBar(`edge${i + 1}`, data.edgeLoads[i.toString()] || 0);
            }
        }
        if (data.cloudLoad !== undefined) {
            updateLoadBar('cloud', data.cloudLoad);
        }
        
        // Animate requests
        console.log('Starting animation...');
        animateResults(data.tasks);
        
        console.log('Rendering results...');
        renderResults(data.tasks, data.avgDelay, data.avgEnergy);
        hideComparison();
        console.log('Simulation complete');
    } catch (error) {
        console.error('Error in runSimulation:', error);
        setSummary('Error: ' + error.message);
    }
}

async function runIFogSimSimulation() {
    const tasks = parseInt(document.getElementById("taskCount").value) || 50;
    const useIFogSim = document.getElementById("useIFogSim").checked;
    setSummary(`Running ${useIFogSim ? 'iFogSim enhanced' : 'traditional'} simulation with ${tasks} tasks...`);
    resetStats();
    
    const resp = await fetch(`/api/simulate-ifogsim?tasks=${tasks}&useIFogSimMetrics=${useIFogSim}`);
    if (!resp.ok) {
        setSummary("Error running iFogSim simulation: " + resp.statusText);
        return;
    }
    const data = await resp.json();
    
    let summaryText = `Average Delay: ${data.avgDelay.toFixed(2)} ms | Average Energy: ${data.avgEnergy.toFixed(2)}`;
    if (data.deviceDistribution) {
        summaryText += ` | Distribution: ${JSON.stringify(data.deviceDistribution)}`;
    }
    setSummary(summaryText);
    
    // Update load bars for 7 edge servers
    if (data.deviceLoads) {
        for (let i = 1; i <= 7; i++) {
            const key = `edge-${i}`;
            if (data.deviceLoads[key] !== undefined) {
                updateLoadBar(`edge${i}`, data.deviceLoads[key]);
            }
        }
        if (data.deviceLoads['cloud'] !== undefined) {
            updateLoadBar('cloud', data.deviceLoads['cloud']);
        }
    }
    
    // Animate requests
    animateResults(data.tasks);
    
    renderResults(data.tasks, data.avgDelay, data.avgEnergy, true);
    hideComparison();
}

function animateResults(tasks) {
    // Animate each request with a delay
    tasks.forEach((task, idx) => {
        setTimeout(() => {
            // Start from bottom-left corner of canvas (scaled)
            const fromPos = { x: 50 * canvasScale, y: 700 * canvasScale };
            let toPos;
            
            if (task.location === 'cloud') {
                toPos = cloudPos;
            } else if (task.location.startsWith('edge-')) {
                const edgeId = parseInt(task.location.split('-')[1]) - 1;
                if (edgePositions[edgeId]) {
                    toPos = edgePositions[edgeId];
                } else {
                    toPos = cloudPos;
                }
            } else {
                // Try to find edge by number (old format)
                const edgeNum = parseInt(task.location.match(/\d+/)?.[0] || 1) - 1;
                toPos = edgePositions[edgeNum] || cloudPos;
            }
            
            animateRequest(fromPos, toPos, task.type);
            
            // Update counters
            updateServerCount(task.location);
        }, idx * 50);
    });
}

function resetStats() {
    ['edge1', 'edge2', 'edge3', 'edge4', 'edge5', 'edge6', 'edge7', 'cloud'].forEach(id => {
        updateLoadBar(id, 0);
        document.getElementById(`${id}-count`).textContent = '0 Requests';
    });
}

function updateLoadBar(serverId, load) {
    const bar = document.querySelector(`#${serverId}-load .load-fill`);
    if (bar) {
        const percentage = Math.min(100, load * 100);
        bar.style.width = percentage + '%';
        bar.style.backgroundColor = percentage > 80 ? '#ff6b6b' : (percentage > 50 ? '#ffd93d' : '#51cf66');
    }
}

function updateServerCount(location) {
    let countId;
    if (location === 'cloud') {
        countId = 'cloud-count';
    } else if (location.startsWith('edge-')) {
        const edgeId = location.split('-')[1];
        countId = `edge${edgeId}-count`;
    } else {
        return;
    }
    
    const countElem = document.getElementById(countId);
    if (countElem) {
        const current = parseInt(countElem.textContent) || 0;
        countElem.textContent = `${current + 1} Requests`;
    }
}

async function compareAlgorithms() {
    const tasks = parseInt(document.getElementById("taskCount").value) || 100;
    setSummary("Comparing DGEM vs iFogSim enhanced...");
    
    const resp = await fetch(`/api/compare-algorithms?tasks=${tasks}`);
    if (!resp.ok) {
        setSummary("Error comparing algorithms: " + resp.statusText);
        return;
    }
    const data = await resp.json();
    
    setSummary("Algorithm comparison completed");
    displayComparison(data);
}

async function showTopology() {
    setSummary("Loading fog topology from iFogSim...");
    
    const resp = await fetch('/api/fog-topology');
    if (!resp.ok) {
        setSummary("Error loading topology: " + resp.statusText);
        return;
    }
    const data = await resp.json();
    
    setSummary(`Fog topology loaded: ${data.totalDevices} devices`);
    displayTopology(data);
}

async function loadStoredResults() {
    setSummary("Loading stored results from database...");
    const resp = await fetch('/api/results');
    if (!resp.ok) {
        setSummary("Error loading results: " + resp.statusText);
        return;
    }
    const data = await resp.json();
    const tasks = data.map(r => ({
        taskId: r.taskId,
        type: r.taskType,
        location: r.location,
        delay: r.delay,
        energy: r.energy
    }));
    const avgDelay = tasks.length ? tasks.reduce((a,b)=>a+b.delay,0)/tasks.length : 0;
    const avgEnergy = tasks.length ? tasks.reduce((a,b)=>a+b.energy,0)/tasks.length : 0;
    renderResults(tasks, avgDelay, avgEnergy);
    hideComparison();
}

function setSummary(text) {
    document.getElementById("summary").innerText = text;
}

function hideComparison() {
    document.getElementById("comparisonSection").style.display = "none";
}

function displayComparison(data) {
    const section = document.getElementById("comparisonSection");
    const content = document.getElementById("comparisonContent");
    
    const traditional = data.traditional_DGEM;
    const iFogSim = data.iFogSim_enhanced;
    const improvements = data.improvements;
    
    // Format distribution nicely
    const formatDistribution = (dist) => {
        if (!dist) return "N/A";
        let cloudCount = 0;
        let edgeCount = 0;
        
        for (const [key, value] of Object.entries(dist)) {
            if (key === 'cloud') {
                cloudCount += value;
            } else if (key.startsWith('edge')) {
                edgeCount += value;
            }
        }
        
        let result = [];
        if (edgeCount > 0) result.push(`Edge Servers: ${edgeCount}`);
        if (cloudCount > 0) result.push(`Cloud: ${cloudCount}`);
        
        return result.length > 0 ? result.join(", ") : "No distribution data";
    };
    
    content.innerHTML = `
        <div class="comparison-grid">
            <div class="comparison-card">
                <h4>Traditional DGEM</h4>
                <p>Avg Delay: ${traditional.avgDelay.toFixed(2)} ms</p>
                <p>Avg Energy: ${traditional.avgEnergy.toFixed(2)}</p>
                <p>Distribution: ${formatDistribution(traditional.distribution)}</p>
            </div>
            <div class="comparison-card">
                <h4>iFogSim Enhanced</h4>
                <p>Avg Delay: ${iFogSim.avgDelay.toFixed(2)} ms</p>
                <p>Avg Energy: ${iFogSim.avgEnergy.toFixed(2)}</p>
                <p>Distribution: ${formatDistribution(iFogSim.distribution)}</p>
            </div>
            <div class="comparison-card highlight">
                <h4>Improvements</h4>
                <p>Delay Reduction: ${improvements.delayReduction}</p>
                <p>Energy Saving: ${improvements.energySaving}</p>
            </div>
        </div>
    `;
    
    section.style.display = "block";
}

function displayTopology(data) {
    const section = document.getElementById("topologySection");
    const content = document.getElementById("topologyContent");
    
    let html = '<div class="topology-grid">';
    const devicesByLevel = {};
    
    data.devices.forEach(device => {
        if (!devicesByLevel[device.level]) {
            devicesByLevel[device.level] = [];
        }
        devicesByLevel[device.level].push(device);
    });
    
    Object.keys(devicesByLevel).sort().forEach(level => {
        html += `<div class="topology-level"><h4>Level ${level}</h4>`;
        devicesByLevel[level].forEach(device => {
            html += `
                <div class="topology-device ${device.type}">
                    <strong>${device.name}</strong><br/>
                    Type: ${device.type}<br/>
                    MIPS: ${device.mips}<br/>
                    Latency: ${device.latency}ms
                </div>
            `;
        });
        html += '</div>';
    });
    html += '</div>';
    
    content.innerHTML = html;
    section.style.display = "block";
}

function renderResults(tasks, avgDelay, avgEnergy, showExtendedInfo = false) {
    setSummary(`Delay: ${avgDelay.toFixed(2)}ms | Energy: ${avgEnergy.toFixed(2)}`);

    const tbody = document.querySelector("#resultsTable tbody");
    tbody.innerHTML = "";
    tasks.forEach(t => {
        const tr = document.createElement("tr");
        tr.innerHTML = `<td>${t.taskId}</td>
                        <td><span class="type-badge ${t.type}">${t.type}</span></td>
                        <td><span class="location-badge">${t.location}</span></td>
                        <td>${(t.delay||0).toFixed(2)}</td>
                        <td>${(t.energy||0).toFixed(2)}</td>`;
        tbody.appendChild(tr);
    });

    const labels = tasks.map(t => t.taskId);
    const delays = tasks.map(t => t.delay || 0);
    const energies = tasks.map(t => t.energy || 0);

    // Delay chart
    const ctx = document.getElementById('delayChart').getContext('2d');
    if (chartInstance) chartInstance.destroy();
    chartInstance = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Task Delay (ms)',
                data: delays,
                borderColor: 'rgb(33, 150, 243)',
                tension: 0.2,
                fill: false,
            }]
        },
        options: {
            responsive: true,
            scales: { y: { beginAtZero: true } },
            plugins: {
                title: {
                    display: true,
                    text: 'Task Delay Over Time',
                    color: '#667eea',
                    font: {
                        size: 16,
                        weight: 'bold'
                    }
                },
                legend: { labels: { color: '#333' } }
            }
        }
    });
    
    // Energy chart
    const ctxEnergy = document.getElementById('energyChart').getContext('2d');
    if (energyChartInstance) energyChartInstance.destroy();
    energyChartInstance = new Chart(ctxEnergy, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Energy Consumption',
                data: energies,
                borderColor: 'rgb(76, 175, 80)',
                backgroundColor: 'rgba(76, 175, 80, 0.1)',
                tension: 0.2,
                fill: true,
            }]
        },
        options: {
            responsive: true,
            scales: { y: { beginAtZero: true } },
            plugins: {
                title: {
                    display: true,
                    text: 'Energy Consumption Over Time',
                    color: '#667eea',
                    font: {
                        size: 16,
                        weight: 'bold'
                    }
                },
                legend: { labels: { color: '#333' } }
            }
        }
    });
}
