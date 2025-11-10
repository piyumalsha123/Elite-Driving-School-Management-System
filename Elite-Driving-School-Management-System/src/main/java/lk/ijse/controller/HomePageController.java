package lk.ijse.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import lk.ijse.bo.BOFactory;
import lk.ijse.bo.BOTypes;
import lk.ijse.bo.custom.CourseBO;
import lk.ijse.bo.custom.EnrollBO;
import lk.ijse.bo.custom.InstructorBO;

import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class HomePageController implements Initializable {

    @FXML
    private AnchorPane ancHomePage;

    @FXML
    private BarChart<String, Number> enrollmentChart;

    @FXML
    private Label lblCoursesCount;

    @FXML
    private Label lblInstructorsCount;

    @FXML
    private Label lblStudentsCount;

    private final CourseBO courseBO = BOFactory.getInstance().getBO(BOTypes.COURSE);
    private final EnrollBO enrollBO = BOFactory.getInstance().getBO(BOTypes.ENROLL);
    private final InstructorBO instructorBO = BOFactory.getInstance().getBO(BOTypes.INSTRUCTOR);


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadCounts();
        loadChart();
    }

    private void loadCounts() {
        try {
            int studentsCount = enrollBO.getAllEnroll().size();
            int coursesCount = courseBO.getAllCourse().size();
            int instructorsCount = instructorBO.getAllInstructor().size(); // if you keep instructor counts in CourseBO or InstructorBO

            lblStudentsCount.setText(String.valueOf(studentsCount));
            lblCoursesCount.setText(String.valueOf(coursesCount));
            lblInstructorsCount.setText(String.valueOf(instructorsCount));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadChart() {
        try {
            enrollmentChart.getData().clear();

            // 🔑 Get course enrollments: Map<CourseName, Count>
            Map<String, Integer> enrollmentData = enrollBO.getEnrollmentCountByCourse();

            ObservableList<XYChart.Data<String, Number>> chartData = FXCollections.observableArrayList();

            for (Map.Entry<String, Integer> entry : enrollmentData.entrySet()) {
                chartData.add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Enrollments");
            series.setData(chartData);

            enrollmentChart.getData().add(series);

            // Optional: style
            CategoryAxis xAxis = (CategoryAxis) enrollmentChart.getXAxis();
            NumberAxis yAxis = (NumberAxis) enrollmentChart.getYAxis();
            xAxis.setTickLabelFill(javafx.scene.paint.Color.WHITE);
            yAxis.setTickLabelFill(javafx.scene.paint.Color.WHITE);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
