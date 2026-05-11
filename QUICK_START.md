# Quick Start Guide - GeoAlert Enterprise

## 🚀 How to Access the Jira Dashboard

### Step 1: Configure Jira Credentials

Edit `src/main/resources/application.yml` and add your Jira credentials:

```yaml
jira:
  url: https://your-company.atlassian.net  # Your Jira instance URL
  username: your-email@company.com          # Your Jira email
  api-token: your-api-token-here           # Generate from Jira settings
  project-key: PROJ                         # Your Jira project key
  auto-create: true
```

**How to get your Jira API token:**
1. Go to https://id.atlassian.com/manage-profile/security/api-tokens
2. Click "Create API token"
3. Give it a name (e.g., "GeoAlert Integration")
4. Copy the token and paste it in application.yml

### Step 2: Start the Application

Open a terminal in the `gps-alert-system` directory and run:

```bash
# On Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# On Mac/Linux
./mvnw spring-boot:run
```

Wait for the application to start. You'll see:
```
Started GeoAlertApplication in X.XXX seconds
```

### Step 3: Access the Dashboard

Open your web browser and go to:

```
http://localhost:8080/
```

You should see the **GeoAlert Enterprise Dashboard** with:
- 📊 Ticket statistics (total count)
- 📈 Three interactive charts (Status, Priority, Type)
- 📋 Recent tickets table
- ✅ Jira connection status

## 🎯 What You'll See

### Dashboard Tab (Default)
- **Total Tickets**: Count of all tickets assigned to you
- **Status Chart**: Doughnut chart showing ticket distribution
- **Priority Chart**: Bar chart with color-coded priorities
- **Type Chart**: Pie chart showing task/bug/incident breakdown
- **Tickets Table**: List of your 10 most recent tickets

### Jira Tickets Tab
- Form to create new Jira tickets
- Template selector (Security, Operations, Compliance)
- Submit button to create tickets directly from the dashboard

### API Docs Tab
- Links to Swagger UI
- Health check endpoint
- Metrics endpoint

## 🔧 Troubleshooting

### "Jira Status: ❌ Not configured"
- Check your Jira credentials in `application.yml`
- Verify your API token is valid
- Ensure the Jira URL is correct (include https://)

### Application won't start
```bash
# Clean and rebuild
.\mvnw.cmd clean install

# Then try running again
.\mvnw.cmd spring-boot:run
```

### Port 8080 already in use
```bash
# Find what's using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F

# Or change the port in application.yml:
server:
  port: 8081  # Use a different port
```

### Charts not loading
- Check browser console (F12) for errors
- Verify internet connection (Chart.js loads from CDN)
- Try refreshing the page (Ctrl+F5)

## 📱 Alternative Access Methods

### Using Docker (if you have Docker installed)
```bash
# Build and run with Docker Compose
docker-compose up --build

# Access at: http://localhost:8080/
```

### Direct API Access
Test the API endpoint directly:
```bash
# Get your tickets (replace with your credentials)
curl http://localhost:8080/api/v1/jira/my-tickets
```

## 🎨 Dashboard Features

### Interactive Charts
- **Click** on chart segments to see details
- **Hover** over elements for tooltips
- Charts automatically update when data changes

### Responsive Design
- Works on desktop, tablet, and mobile
- Charts resize automatically
- Tables scroll horizontally on small screens

## 📚 Additional Resources

- **Full Documentation**: See `JIRA_DASHBOARD_IMPLEMENTATION.md`
- **Enterprise Features**: See `ENTERPRISE_FEATURES_ADDED.md`
- **API Documentation**: http://localhost:8080/swagger-ui.html (after starting)
- **Health Check**: http://localhost:8080/actuator/health

## 🆘 Need Help?

If you encounter issues:
1. Check the application logs in the terminal
2. Review `JIRA_DASHBOARD_IMPLEMENTATION.md` for detailed troubleshooting
3. Verify all prerequisites are installed (Java 17+, Maven)

---

**Quick Access URL**: http://localhost:8080/

**Default Port**: 8080

**Status**: Ready to use after configuration