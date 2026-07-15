package com.sample.demo.newcontroller;


import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.sample.demo.BloodGroup;
import com.sample.demo.Course;
import com.sample.demo.Student;
import com.sample.demo.StudentCard;
import com.sample.demo.Teacher;
import com.sample.demo.repo.CourseRepo;
import com.sample.demo.repo.StudentCardRepo;
import com.sample.demo.repo.StudentRepo;
import com.sample.demo.repo.TeacherRepo;

@Controller
public class NewController {
	
	@Autowired
	private StudentRepo repo;
	
	@Autowired
	private TeacherRepo teacherRepo;
	
	@Autowired
	private StudentCardRepo SCrepo;
	
	@Autowired
	private CourseRepo courseRepo;
	
	@Autowired
	private TemplateEngine templateEngine;
	
	private static final Logger log =
	        LoggerFactory.getLogger(NewController.class);
	
	//trial
	@GetMapping("/users")
	   public String users() {
	       return "users";
	   }
	
	@GetMapping("/students/card/pdf")
	public ResponseEntity<byte[]> downloadCardPdf(
	        @RequestParam Integer id) throws Exception {
		
		log.info("Generating PDF for Student {}", id);
		
	    Student student = repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Student not found"));

	    Context context = new Context();

	    context.setVariable("student", student);
	    context.setVariable("card", student.getCard());
	    
	    String photoBase64 =
	            Base64.getEncoder()
	                  .encodeToString(student.getCard().getPhoto());

	    context.setVariable("photoBase64", photoBase64);
	    context.setVariable("photoType",
	            student.getCard().getPhotoType());

	    String html =
	            templateEngine.process(
	                    "card-pdf",
	                    context);

	    ByteArrayOutputStream outputStream =
	            new ByteArrayOutputStream();

	    PdfRendererBuilder builder =
	            new PdfRendererBuilder();

	    builder.withHtmlContent(html, null);

	    builder.toStream(outputStream);

	    builder.run();
	    
	    log.info("PDF generated successfully for Student {}", id);

	    return ResponseEntity.ok()

	            .header(
	                    HttpHeaders.CONTENT_DISPOSITION,
	                    "attachment; filename=student-card.pdf")

	            .contentType(MediaType.APPLICATION_PDF)

	            .body(outputStream.toByteArray());

	}
	
	@GetMapping("/courses")
	public String getCourses(Model model) {
		model.addAttribute("courses", courseRepo.findAll());
	
	    return "courses";
	}
	
	@PostMapping("/students/courses")
	public String saveCourses(

	        @RequestParam Integer studentId,

	        @RequestParam List<Integer> courseIds) {

	    log.info(
	        "Assigning {} course(s) to Student {}",
	        courseIds.size(),
	        studentId
	    );

	    Student student = repo.findById(studentId)
	            .orElseThrow(() ->
	                    new RuntimeException("Student not found"));

	    List<Course> courses =
	            courseRepo.findAllById(courseIds);

	    student.setCourses(courses);

	    repo.save(student);

	    log.info(
	        "Successfully assigned {} course(s) to Student {}",
	        courseIds.size(),
	        studentId
	    );

	    return "redirect:/students";
	}
	
	@GetMapping("/students/courses")
	public String assignCourses(
	        @RequestParam Integer id,
	        Model model) {
		
	    Student student = repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Student not found"));
	    
	    model.addAttribute("student", student);

	    model.addAttribute("courses", courseRepo.findAll());

	    return "assign-courses";
	}
	
	@GetMapping("/students/card/edit")
	public String editCard(
	        @RequestParam Integer id,
	        Model model) {

	    Student student = repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Student not found"));

	    model.addAttribute("student", student);
	    model.addAttribute("card", student.getCard());
	    model.addAttribute("bloodGroups", BloodGroup.values());

	    return "edit-card";
	}
	
	@PostMapping("/students/card/edit")
	public String updateCard(
	        @RequestParam Integer studentId,
	        StudentCard card) {
		
		log.info("Updating student card for Student {}", studentId);
		
	    Student student = repo.findById(studentId)
	            .orElseThrow(() ->
	                    new RuntimeException("Student not found"));

	    card.setStudent(student);
	    student.setCard(card);

	    SCrepo.save(card);
	    
	    log.info("Student card updated successfully for Student {}", studentId);
	    
	    return "redirect:/students";
	}
	
	@GetMapping("/students/card/view")
	public String viewCard(
	        @RequestParam Integer id,
	        Model model) {

	    Student student = repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Student not found"));

	    model.addAttribute("student", student);
	    model.addAttribute("card", student.getCard());

	    return "view-card";
	}
	
	@GetMapping("/students/card/photo")
	public ResponseEntity<byte[]> getPhoto(
	        @RequestParam Integer id) {
		
		log.debug("Fetching photo for Card {}", id);
		
	    StudentCard card = SCrepo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Card not found"));

	    return ResponseEntity.ok()
	    		.contentType(MediaType.parseMediaType(card.getPhotoType()))
	            .body(card.getPhoto());
	}
	
	@PostMapping("/students/card/create")
	public String createStudentCard(
	        @RequestParam Integer studentId,
	        @RequestParam("imageFile") MultipartFile imageFile,
	        StudentCard card) throws Exception {
		
		log.info("Creating student card for Student {}", studentId);

	    Student student = repo.findById(studentId)
	            .orElseThrow(() ->
	                    new RuntimeException("Student not found"));

	    card.setStudent(student);
	    student.setCard(card);
	    card.setPhoto(imageFile.getBytes());
	    card.setPhotoType(imageFile.getContentType());
	    
	    SCrepo.save(card);
	    
	    log.info("Student card created successfully for Student {}", studentId);

	    return "redirect:/students";
	}
	@GetMapping("/teachers")
	public String getTeachers(Model model) {

	    model.addAttribute("teachers", teacherRepo.findAll());

	    return "teachers";
	}
	
	@GetMapping("/students")
	   public String getStudents(@RequestParam(defaultValue = "0") int page,Model model) {
		
		log.info("Fetching students. Page={}", page);
		
		Page<Student> studentPage = repo.findAll(PageRequest.of(page,5));
		
		model.addAttribute("students", studentPage.getContent());
	    model.addAttribute("currentPage", page);
	    model.addAttribute("totalPages", studentPage.getTotalPages());

	    log.info("Loaded {} students", studentPage.getNumberOfElements());
	    
	    return "students";
	}
	
	@GetMapping("/teachers/add")
	public String addTeacherPage() {
	    return "add-teacher";
	}
	
	@GetMapping("/courses/add")
	public String addCourse() {
	    return "add-course";
	}
	
	@GetMapping("/courses/edit")
	public String editCourse(@RequestParam Integer id, Model model) {
		
	    Course course = courseRepo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Course not found"));
	    
	    model.addAttribute("course", course);
	    
	    return "edit-course";
	}
	
	@PostMapping("/courses/edit")
	public String updateCourse(Course course) {
		
		log.info(
			    "Updating course '{}' (ID={})",
			    course.getCourseName(),
			    course.getId()
			);
		
	    courseRepo.save(course);
	    
	    log.info("Course '{}' updated", course.getCourseName());
	    
	    return "redirect:/courses";
	}
	
	@GetMapping("/courses/delete")
	public String deleteCourse(@RequestParam Integer id) {
		
		log.warn("Deleting course ID {}", id);
		
	    courseRepo.deleteById(id);
	    
	    log.info("Course {} deleted", id);
	    
	    return "redirect:/courses";
	}
	
	@PostMapping("/courses/add")
	public String addCourse(Course course) {
		
		log.info("Adding course '{}'", course.getCourseName());

		courseRepo.save(course);

		log.info("Course '{}' created", course.getCourseName());

	    return "redirect:/courses";
	}
	
	@PostMapping("/teachers/add")
	public String addTeacher(Teacher teacher) {
		
		log.info("Adding teacher '{}'", teacher.getName());
		
	    teacherRepo.save(teacher);
	    
	    log.info("Teacher '{}' added", teacher.getName());
	    
	    return "redirect:/teachers";
	}
	
	@GetMapping("/teachers/students")
	public String teacherStudents(
	        @RequestParam Integer id,
	        Model model) {

	    Teacher teacher = teacherRepo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Teacher not found"));

	    model.addAttribute("teacher", teacher);

	    return "teacher-students";
	}
	
	@PostMapping("/students/add")
	public String addStudent(Student student) {
		
		log.info(">>> addStudent() method entered");
		
		log.info("Adding student '{}'", student.getName());
		
	    repo.save(student);
	    
	    log.info("Student '{}' added successfully with ID {}", student.getName(), student.getId());
	    
	    return "redirect:/students";
	}
	
	@PostMapping("/students/assign")
	public String assignTeacher(
	        @RequestParam Integer studentId,
	        @RequestParam Integer teacherId) {
		
		log.info(
				"Assigning Teacher {} to Student {}",
				teacherId,
				studentId
				);
		
	    Student student = repo.findById(studentId)
	            .orElseThrow(() -> new RuntimeException("Student not found"));

	    Teacher teacher = teacherRepo.findById(teacherId)
	            .orElseThrow(() -> new RuntimeException("Teacher not found"));

	    student.setTeacher(teacher);

	    repo.save(student);
	    
	    log.info(
	    		"Teacher {} assigned successfully to Student {}",
	    		teacherId,
	    		studentId
	    		);
	    
	    return "redirect:/students";
	}
	
	@GetMapping("/students/assign")
	public String assignTeacherPage(
	        @RequestParam Integer id,
	        Model model) {

	    Student student =
	            repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Student not found"));

	    model.addAttribute("student", student);

	    model.addAttribute(
	            "teachers",
	            teacherRepo.findAll());

	    return "assign-teacher";
	}
	
	@GetMapping("/students/card/create")
	public String createStudentCard(
	        @RequestParam Integer id,
	        Model model) {

	    Student student =
	            repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Student not found"));

	    model.addAttribute("student", student);
	    model.addAttribute("bloodGroups", BloodGroup.values());

	    return "create-card";
	}
	
	@GetMapping("/teachers/edit")
	public String editTeacher(
	        @RequestParam Integer id,
	        Model model) {

	    Teacher teacher = teacherRepo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Teacher not found"));

	    model.addAttribute("teacher", teacher);

	    return "edit-teacher";
	}
	
	@PostMapping("/teachers/update")
	public String updateTeacher(Teacher updatedTeacher) {
		
		log.info("Updating teacher ID {}", updatedTeacher.getId());
		
	    Teacher teacher = teacherRepo.findById(updatedTeacher.getId())
	            .orElseThrow(() ->
	                    new RuntimeException("Teacher not found"));

	    teacher.setName(updatedTeacher.getName());
	    teacher.setSubject(updatedTeacher.getSubject());

	    teacherRepo.save(teacher);
	    
	    log.info("Teacher '{}' updated", teacher.getName());
	    
	    return "redirect:/teachers";
	}
	
	@GetMapping("/students/edit")
	public String editStudent(
	        @RequestParam Integer id,
	        Model model) {

	    Student student = repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Student not found"));

	    model.addAttribute("student", student);

	    return "edit";
	}
	@PostMapping("/students/update")
	public String updateStudent(
	        Student updatedStudent) {
		
		log.info("Updating student ID {}", updatedStudent.getId());
		
	    Student student =
	            repo.findById(
	                    updatedStudent.getId())
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Student not found"));

	    student.setName(
	            updatedStudent.getName());

	    student.setAge(
	            updatedStudent.getAge());

	    repo.save(student);
	    
	    log.info("Student ID {} updated successfully", student.getId());
	    
	    return "redirect:/students";
	}
	@GetMapping("/students/delete/{id}")
	public String deleteStudent(
	        @PathVariable Integer id) {
		
		log.warn("Deleting student ID {}", id);
		
	    repo.deleteById(id);
	    
	    log.info("Student ID {} deleted successfully", id);
	    
	    return "redirect:/students";
	}
	//trial
	@GetMapping("/test")
	@ResponseBody
	public String test() {

	    List<Student> students =
	            repo.search(null, 18, 25);

	    return "Students Found: " + students.size();
	}
	
	@GetMapping("/")
	public String home() {
	    return "redirect:/students";
	}
	
	@GetMapping("/students/search")
	public String searchStudents(	
		
	        @RequestParam(required = false)
	        String name,

	        @RequestParam(required = false)
	        Integer minAge,

	        @RequestParam(required = false)
	        Integer maxAge,
	        
	        Model model) {
		
	    model.addAttribute("currentPage", 0);
	    model.addAttribute("totalPages", 1);
	    
	    List<Student> students = repo.search(name,minAge,maxAge);
	    
	    log.info(
				"Searching students Name={}, MinAge={}, MaxAge={}",
				name,
				minAge,
				maxAge
				);
		
	    
	    log.info("{} students found", students.size());

	    model.addAttribute("students",students);
	    
	    return "students";
	}
}