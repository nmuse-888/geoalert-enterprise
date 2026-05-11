from docx import Document

# Load the document
doc = Document('GeoAlert_Project_Summary.docx')

# Find the "5. Jira Integration" section and add dashboard info after it
found_jira_section = False
insert_index = None

for i, para in enumerate(doc.paragraphs):
    if '5. Jira Integration' in para.text:
        found_jira_section = True
    elif found_jira_section and para.text.strip() == '6. Exception Handling':
        insert_index = i
        break

if insert_index:
    # Insert new content before "6. Exception Handling"
    doc.paragraphs[insert_index].insert_paragraph_before('Interactive HTML dashboard with three tabs (Dashboard, Jira Tickets, API Docs)')
    doc.paragraphs[insert_index + 1].insert_paragraph_before('Real-time Jira ticket visualization with Chart.js 4.4.0')
    doc.paragraphs[insert_index + 2].insert_paragraph_before('Dashboard displays: ticket statistics, status/priority/type charts, recent tickets table')
    doc.paragraphs[insert_index + 3].insert_paragraph_before('GET /api/v1/jira/my-tickets endpoint for assigned ticket analytics')
    doc.paragraphs[insert_index + 4].insert_paragraph_before()

# Add new section after Documentation Created
doc_section_found = False
for i, para in enumerate(doc.paragraphs):
    if 'Documentation Created' in para.text and para.style.name.startswith('Heading'):
        doc_section_found = True
    elif doc_section_found and 'Remaining Work' in para.text:
        # Insert new documentation entry before "Remaining Work"
        doc.paragraphs[i].insert_paragraph_before()
        p = doc.paragraphs[i].insert_paragraph_before('4. JIRA_DASHBOARD_IMPLEMENTATION.md')
        p.runs[0].bold = True
        
        doc.paragraphs[i + 1].insert_paragraph_before('Complete implementation guide for the Jira ticket dashboard:')
        doc.paragraphs[i + 2].insert_paragraph_before('Backend API endpoint with ticket statistics and aggregations')
        doc.paragraphs[i + 3].insert_paragraph_before('Interactive charts using Chart.js (doughnut, bar, pie charts)')
        doc.paragraphs[i + 4].insert_paragraph_before('Real-time dashboard with responsive design')
        doc.paragraphs[i + 5].insert_paragraph_before('Configuration guide and troubleshooting steps')
        doc.paragraphs[i + 6].insert_paragraph_before()
        
        p = doc.paragraphs[i + 7].insert_paragraph_before('5. QUICK_START.md')
        p.runs[0].bold = True
        
        doc.paragraphs[i + 8].insert_paragraph_before('Step-by-step guide for accessing the Jira dashboard:')
        doc.paragraphs[i + 9].insert_paragraph_before('Jira configuration instructions with API token setup')
        doc.paragraphs[i + 10].insert_paragraph_before('Application startup commands for Windows/Mac/Linux')
        doc.paragraphs[i + 11].insert_paragraph_before('Browser access at http://localhost:8080/')
        doc.paragraphs[i + 12].insert_paragraph_before('Comprehensive troubleshooting section')
        doc.paragraphs[i + 13].insert_paragraph_before()
        break

# Update the API Endpoints section
for i, para in enumerate(doc.paragraphs):
    if para.text.strip() == 'API Endpoints':
        # Add new endpoint after existing ones
        for j in range(i + 1, len(doc.paragraphs)):
            if doc.paragraphs[j].text.strip().startswith('GET /actuator/health'):
                doc.paragraphs[j + 1].insert_paragraph_before('GET /api/v1/jira/my-tickets - Get assigned Jira tickets with statistics')
                break
        break

# Update completion status
for para in doc.paragraphs:
    if 'Current Status: 45-50% Complete' in para.text:
        para.text = 'Current Status: 55-60% Complete'
        break

# Update metrics
for i, para in enumerate(doc.paragraphs):
    if 'Documentation Pages' in para.text:
        # Find the next paragraph with the value
        if i + 1 < len(doc.paragraphs):
            next_para = doc.paragraphs[i + 1]
            if '5 comprehensive docs' in next_para.text:
                next_para.text = '7 comprehensive docs'
        break

# Update completion percentage in metrics table
for i, para in enumerate(doc.paragraphs):
    if 'Completion Status' in para.text:
        if i + 1 < len(doc.paragraphs):
            next_para = doc.paragraphs[i + 1]
            if '45-50%' in next_para.text:
                next_para.text = '55-60%'
        break

# Save to a new file
doc.save('GeoAlert_Project_Summary_Updated.docx')
print("SUCCESS: Document updated successfully!")
print("\nSaved as: GeoAlert_Project_Summary_Updated.docx")
print("\nChanges made:")
print("- Added Jira Dashboard features to section 5")
print("- Added JIRA_DASHBOARD_IMPLEMENTATION.md to documentation section")
print("- Added QUICK_START.md to documentation section")
print("- Added GET /api/v1/jira/my-tickets endpoint")
print("- Updated completion status from 45-50% to 55-60%")
print("- Updated documentation count from 5 to 7 docs")
print("\nWARNING: Please close the original file and replace it with the updated version.")

# Made with Bob
