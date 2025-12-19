const UPDATE_INTERVAL = 2000;
const MAX_HISTORY = 30;
let heartRateHistory = new Array(MAX_HISTORY).fill(70); // Initial placeholder data
let canvas, ctx;

function startMonitoring() {
    initGraph();
    updateClock();
    setInterval(updateClock, 1000);

    fetchData();
    setInterval(fetchData, UPDATE_INTERVAL);
}

function initGraph() {
    canvas = document.getElementById('heartGraph');
    ctx = canvas.getContext('2d');
    
    // Set internal resolution to match CSS width for sharpness
    // We delay slightly to ensure layout is done, or just set static for now
    canvas.width = canvas.offsetWidth;
    canvas.height = canvas.offsetHeight;

    window.addEventListener('resize', () => {
        canvas.width = canvas.offsetWidth;
        canvas.height = canvas.offsetHeight;
        drawGraph();
    });
    
    drawGraph();
}

function updateClock() {
    const now = new Date();
    document.getElementById('clock').innerText = now.toLocaleTimeString();
}

async function fetchData() {
    try {
        const response = await fetch('/api/data');
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        const data = await response.json();
        updateUI(data);
        logSystem(`Data received: Heart Rate ${data.heartRate} bpm, Temp ${data.temperature}°C`);
    } catch (error) {
        console.error('Fetch error:', error);
        logSystem('Connection lost...', true);
    }
}

function updateUI(data) {
    if (!data) return;

    // Heart Rate
    document.getElementById('heartRate').innerText = data.heartRate;
    
    // Update Graph History
    heartRateHistory.push(data.heartRate);
    if (heartRateHistory.length > MAX_HISTORY) {
        heartRateHistory.shift();
    }
    drawGraph();

    // Temperature
    document.getElementById('temp').innerText = data.temperature.toFixed(1);
    const tempStatus = document.getElementById('tempStatus');
    if (data.temperature > 37.5) {
        tempStatus.innerText = 'YÜKSEK ATEŞ';
        tempStatus.style.color = 'red';
    } else {
        tempStatus.innerText = 'NORMAL';
        tempStatus.style.color = '#4caf50';
    }

    // SpO2
    const spo2 = data.spo2;
    document.getElementById('spo2').innerText = spo2;
    document.getElementById('spo2Bar').style.width = `${spo2}%`;
    if (spo2 < 95) {
        document.getElementById('spo2Bar').style.backgroundColor = 'orange';
    } else {
        document.getElementById('spo2Bar').style.backgroundColor = '#4caf50';
    }
}

function drawGraph() {
    if (!ctx) return;

    const width = canvas.width;
    const height = canvas.height;

    // Clear
    ctx.clearRect(0, 0, width, height);

    // Styling
    ctx.strokeStyle = '#ff4757';
    ctx.lineWidth = 2;
    ctx.lineJoin = 'round';
    
    // Draw Line
    ctx.beginPath();
    
    // Map values to canvas coordinates
    // Assuming typical heart rate 40-140 bpm for range normalization
    const minHR = 40;
    const maxHR = 150;
    const range = maxHR - minHR;
    
    const stepX = width / (MAX_HISTORY - 1);

    for (let i = 0; i < heartRateHistory.length; i++) {
        const hr = heartRateHistory[i];
        
        // Normalize Y: pure math to flip coordinate (0 is top)
        // Y = height - ((hr - min) / range * height)
        let normalizedY = height - ((hr - minHR) / range * height);
        
        // Clamp
        if (normalizedY < 0) normalizedY = 0;
        if (normalizedY > height) normalizedY = height;

        const x = i * stepX;
        
        if (i === 0) {
            ctx.moveTo(x, normalizedY);
        } else {
            ctx.lineTo(x, normalizedY);
        }
    }
    ctx.stroke();

    // Add a small circle at the latest point
    if (heartRateHistory.length > 0) {
        const lastIndex = heartRateHistory.length - 1;
        const lastHR = heartRateHistory[lastIndex];
        const lastX = lastIndex * stepX;
        let lastY = height - ((lastHR - minHR) / range * height);
        if (lastY < 0) lastY = 0;
        if (lastY > height) lastY = height;

        ctx.fillStyle = '#ff4757';
        ctx.beginPath();
        ctx.arc(lastX, lastY, 3, 0, Math.PI * 2);
        ctx.fill();
    }
}

function logSystem(message, isError = false) {
    const logContainer = document.getElementById('logs');
    const entry = document.createElement('div');
    entry.className = 'log-entry';
    entry.style.color = isError ? '#ff4444' : '#aaaaaa'; // Updated for dark theme visibility
    entry.style.fontSize = '12px';
    entry.style.marginBottom = '4px';
    const time = new Date().toLocaleTimeString();
    entry.innerText = `[${time}] ${message}`;

    logContainer.prepend(entry);

    // Limit logs
    if (logContainer.children.length > 20) {
        logContainer.removeChild(logContainer.lastChild);
    }
}

// Start
document.addEventListener('DOMContentLoaded', startMonitoring);
