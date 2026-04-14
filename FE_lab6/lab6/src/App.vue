<template>
  <div class="container mt-5">
    
    <div v-if="!isLoggedIn" class="row justify-content-center">
      <div class="col-md-5">
        <div class="card shadow-lg border-0 rounded-3 mt-5">
          <div class="card-header bg-dark text-white text-center py-3">
            <h4 class="mb-0 fw-bold">HỆ THỐNG BẢO MẬT JWT</h4>
          </div>
          <div class="card-body p-4">
            <div class="mb-3">
              <label class="form-label text-secondary fw-bold">Email (Tài khoản):</label>
              <input type="email" class="form-control" v-model="loginForm.username" placeholder="admin@gmail.com" @keyup.enter="login">
            </div>
            <div class="mb-4">
              <label class="form-label text-secondary fw-bold">Mật khẩu:</label>
              <input type="password" class="form-control" v-model="loginForm.password" placeholder="123" @keyup.enter="login">
            </div>
            <div class="d-grid">
              <button class="btn btn-primary btn-lg fw-bold" @click="login">ĐĂNG NHẬP</button>
            </div>
            <div v-if="loginError" class="alert alert-danger mt-3 text-center mb-0">
              {{ loginError }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else>
      <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
        <h2 class="text-primary fw-bold mb-0">QUẢN LÝ SINH VIÊN</h2>
        <div>
          <span class="me-3 text-success fw-bold">Trạng thái: Đã xác thực JWT</span>
          <button class="btn btn-outline-danger fw-bold" @click="logout">Đăng Xuất</button>
        </div>
      </div>

      <div class="row">
        <div class="col-md-4">
          <div class="card p-4 mb-4 shadow-sm border-0 bg-light">
            <h5 class="mb-3 text-dark fw-bold">Thông tin sinh viên</h5>
            <div class="mb-3">
              <label class="form-label">Mã sinh viên (Id):</label>
              <input type="text" class="form-control" v-model="student.id" :disabled="isEditing" placeholder="Nhập mã SV...">
            </div>
            <div class="mb-3">
              <label class="form-label">Họ và tên:</label>
              <input type="text" class="form-control" v-model="student.name" placeholder="Nhập họ tên...">
            </div>
            <div class="mb-3">
              <label class="form-label">Điểm TB:</label>
              <input type="number" class="form-control" v-model="student.mark" step="0.1">
            </div>
            <div class="mb-3">
              <label class="form-label d-block">Giới tính:</label>
              <div class="form-check form-check-inline">
                <input class="form-check-input" type="radio" v-model="student.gender" :value="true" id="male">
                <label class="form-check-label" for="male">Nam</label>
              </div>
              <div class="form-check form-check-inline">
                <input class="form-check-input" type="radio" v-model="student.gender" :value="false" id="female">
                <label class="form-check-label" for="female">Nữ</label>
              </div>
            </div>
            <div class="mt-3 d-flex gap-2">
              <button v-if="!isEditing" class="btn btn-primary flex-fill" @click="createStudent">Thêm mới</button>
              <button v-if="isEditing" class="btn btn-success flex-fill" @click="updateStudent">Cập nhật</button>
              <button class="btn btn-secondary flex-fill" @click="resetForm">Làm mới</button>
            </div>
          </div>
        </div>

        <div class="col-md-8">
          <div class="card p-4 shadow-sm border-0">
            <table class="table table-hover align-middle">
              <thead class="table-dark">
                <tr>
                  <th>Id</th>
                  <th>Name</th>
                  <th>Gender</th>
                  <th>Mark</th>
                  <th class="text-center">Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="sv in students" :key="sv.id">
                  <td class="fw-bold">{{ sv.id }}</td>
                  <td>{{ sv.name }}</td>
                  <td>{{ sv.gender ? 'Nam' : 'Nữ' }}</td>
                  <td><span class="badge bg-info text-dark fs-6">{{ sv.mark }}</span></td>
                  <td class="text-center">
                    <button class="btn btn-sm btn-warning me-2" @click="editStudent(sv)">Sửa</button>
                    <button class="btn btn-sm btn-danger" @click="deleteStudent(sv.id)">Xóa</button>
                  </td>
                </tr>
                <tr v-if="students.length === 0">
                  <td colspan="5" class="text-center text-muted py-4">Không có dữ liệu sinh viên.</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

// --- BIẾN TRẠNG THÁI ---
const host = "http://localhost:8080";
const isLoggedIn = ref(false);
const loginError = ref('');
const loginForm = ref({ username: 'admin@gmail.com', password: '123' }); // Để sẵn acc ADMIN

const students = ref([]);
const student = ref({ id: '', name: '', mark: 0.0, gender: true });
const isEditing = ref(false);

// --- 1. LOGIN & XỬ LÝ TOKEN ---
const login = async () => {
  try {
    loginError.value = '';
    // Gửi request lên API login
    const response = await axios.post(`${host}/poly/login`, loginForm.value);
    
    // Lấy Token từ Backend trả về
    const token = response.data.token;
    
    // Lưu Token vào LocalStorage (Bộ nhớ trình duyệt) để F5 không bị mất đăng nhập
    localStorage.setItem('jwt_token', token);
    
    // Cấu hình Axios: Gắn Token vào Header của mọi request gửi đi
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    
    isLoggedIn.value = true;
    fetchStudents(); // Gọi API lấy data sinh viên
  } catch (error) {
    console.error("Lỗi đăng nhập:", error);
    loginError.value = "Sai tài khoản, mật khẩu hoặc Backend Spring Boot chưa chạy!";
  }
};

const logout = () => {
  // Xóa Token khỏi trình duyệt
  localStorage.removeItem('jwt_token');
  delete axios.defaults.headers.common['Authorization'];
  isLoggedIn.value = false;
  students.value = [];
};

// --- 2. API QUẢN LÝ SINH VIÊN ---
const fetchStudents = async () => {
  try {
    const response = await axios.get(`${host}/students`);
    students.value = response.data;
  } catch (error) {
    if(error.response && error.response.status === 403) {
      alert("Lỗi 403: Tài khoản của bạn không có quyền truy cập dữ liệu này!");
    } else {
      console.error(error);
    }
  }
};

const createStudent = async () => {
  if (!student.value.id || !student.value.name) return alert("Vui lòng nhập đủ mã và tên!");
  try {
    await axios.post(`${host}/students`, student.value);
    alert("Thêm thành công!");
    fetchStudents();
    resetForm();
  } catch (error) {
    alert("Lỗi thêm dữ liệu! (ID đã tồn tại hoặc bạn không có quyền)");
  }
};

const editStudent = (sv) => {
  student.value = { ...sv };
  isEditing.value = true;
};

const updateStudent = async () => {
  try {
    await axios.put(`${host}/students/${student.value.id}`, student.value);
    alert("Cập nhật thành công!");
    fetchStudents();
    resetForm();
  } catch (error) {
    alert("Lỗi cập nhật dữ liệu!");
  }
};

const deleteStudent = async (id) => {
  if (!confirm(`Xóa sinh viên ${id}?`)) return;
  try {
    await axios.delete(`${host}/students/${id}`);
    fetchStudents();
  } catch (error) {
    alert("Lỗi khi xóa!");
  }
};

const resetForm = () => {
  student.value = { id: '', name: '', mark: 0.0, gender: true };
  isEditing.value = false;
};

// --- KIỂM TRA TRẠNG THÁI KHI VỪA MỞ TRANG ---
onMounted(() => {
  // Kiểm tra xem trong máy có Token từ lần đăng nhập trước không
  const token = localStorage.getItem('jwt_token');
  if (token) {
    // Nếu có, tự động gắn vào Header và chuyển vào thẳng màn hình Quản lý
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    isLoggedIn.value = true;
    fetchStudents();
  }
});
</script>

<style scoped>
body { background-color: #f4f7f6; }
</style>