const API = '/api/v1/employees';
const form = document.getElementById('employeeForm');
const tableBody = document.getElementById('employeeTable');
const alertBox = document.getElementById('alertBox');
const today = new Date().toISOString().slice(0, 10);
document.getElementById('doj').max = today;

function showAlert(message, type = 'success') {
  alertBox.className = `alert alert-${type}`;
  alertBox.textContent = message;
  window.scrollTo({ top: 0, behavior: 'smooth' });
}
function clearAlert() {
  alertBox.className = 'alert d-none';
  alertBox.textContent = '';
}
async function request(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }
  });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const data = await response.json();
      message = data.message || message;
    } catch (_) {}
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}
function renderEmployees(employees) {
  tableBody.innerHTML = '';
  if (!employees.length) {
    tableBody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">No employees found</td></tr>';
    return;
  }
  employees.forEach(employee => {
    const row = document.createElement('tr');
    [employee.empNo, employee.empName, employee.doj, employee.gender,
     Number(employee.bsalary).toFixed(2)].forEach(value => {
      const cell = document.createElement('td');
      cell.textContent = value ?? '';
      row.appendChild(cell);
    });
    const actions = document.createElement('td');
    const edit = document.createElement('button');
    edit.className = 'btn btn-sm btn-warning action-btn';
    edit.textContent = 'Edit';
    edit.addEventListener('click', () => startEdit(employee));
    const del = document.createElement('button');
    del.className = 'btn btn-sm btn-danger action-btn';
    del.textContent = 'Delete';
    del.addEventListener('click', () => deleteEmployee(employee.empNo));
    actions.append(edit, del);
    row.appendChild(actions);
    tableBody.appendChild(row);
  });
}
async function loadEmployees(url = API) {
  clearAlert();
  try {
    renderEmployees(await request(url));
  } catch (error) {
    showAlert(error.message, 'danger');
  }
}
function resetForm() {
  form.reset();
  document.getElementById('empNo').value = '';
  document.getElementById('formHeading').textContent = 'Add Employee';
  document.getElementById('saveButton').textContent = 'Save Employee';
  document.getElementById('cancelEdit').hidden = true;
}
function startEdit(employee) {
  document.getElementById('empNo').value = employee.empNo;
  document.getElementById('empName').value = employee.empName;
  document.getElementById('doj').value = employee.doj;
  document.getElementById('gender').value = employee.gender;
  document.getElementById('bsalary').value = employee.bsalary;
  document.getElementById('formHeading').textContent = 'Update Employee';
  document.getElementById('saveButton').textContent = 'Update Employee';
  document.getElementById('cancelEdit').hidden = false;
  window.scrollTo({ top: 0, behavior: 'smooth' });
}
form.addEventListener('submit', async event => {
  event.preventDefault();
  clearAlert();
  const id = document.getElementById('empNo').value;
  const payload = {
    empName: document.getElementById('empName').value.trim(),
    doj: document.getElementById('doj').value,
    gender: document.getElementById('gender').value,
    bsalary: Number(document.getElementById('bsalary').value)
  };
  if (!payload.empName || !payload.doj || !payload.gender || !(payload.bsalary > 0)) {
    showAlert('Enter all required fields and a salary greater than zero.', 'warning');
    return;
  }
  if (payload.doj > today) {
    showAlert('Date of joining cannot be in the future.', 'warning');
    return;
  }
  try {
    await request(id ? `${API}/${id}` : API, {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(payload)
    });
    showAlert(id ? 'Employee updated successfully.' : 'Employee added successfully.');
    resetForm();
    await loadEmployees();
  } catch (error) {
    showAlert(error.message, 'danger');
  }
});
async function deleteEmployee(id) {
  if (!confirm(`Delete employee ${id}? This action cannot be undone.`)) return;
  try {
    await request(`${API}/${id}`, { method: 'DELETE' });
    showAlert('Employee deleted successfully.');
    await loadEmployees();
  } catch (error) {
    showAlert(error.message, 'danger');
  }
}
document.getElementById('refreshButton').addEventListener('click', () => loadEmployees());
document.getElementById('showAllButton').addEventListener('click', () => loadEmployees());
document.getElementById('cancelEdit').addEventListener('click', resetForm);
document.getElementById('prefixButton').addEventListener('click', () => {
  const letter = document.getElementById('prefixLetter').value.trim();
  if (!letter) return showAlert('Enter a starting letter.', 'warning');
  loadEmployees(`${API}/reports/prefix?letter=${encodeURIComponent(letter)}`);
});
document.getElementById('experienceButton').addEventListener('click', () => {
  const years = document.getElementById('years').value;
  if (years === '' || Number(years) < 0) return showAlert('Enter a valid number of years.', 'warning');
  loadEmployees(`${API}/reports/experience?years=${encodeURIComponent(years)}`);
});
document.getElementById('salaryButton').addEventListener('click', () => {
  const salary = document.getElementById('minSalary').value;
  if (salary === '' || Number(salary) <= 0) return showAlert('Enter a salary greater than zero.', 'warning');
  loadEmployees(`${API}/reports/salary?minSalary=${encodeURIComponent(salary)}`);
});
loadEmployees();
