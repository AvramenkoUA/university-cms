package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

import java.util.stream.IntStream;

@Component
public class CourseGenerator {

    private static final Logger log = LoggerFactory.getLogger(CourseGenerator.class);
    String[] courseNames = {
            "Programming Fundamentals", "Object-Oriented Programming", "Data Structures", "Algorithms",
            "Database Systems", "Operating Systems", "Computer Networks", "Software Engineering",
            "Web Development", "Mobile Development", "Cybersecurity", "Artificial Intelligence",
            "Machine Learning", "Cloud Computing", "Distributed Systems", "Computer Architecture",
            "Discrete Mathematics", "Linear Algebra", "Calculus", "Probability and Statistics",
            "Physics", "Chemistry", "Economics", "Project Management", "Human-Computer Interaction",
            "DevOps", "Big Data", "Computer Graphics", "Embedded Systems", "Compiler Design"
    };

    String[] courseDescriptions = {
            "Introduction to programming concepts and problem solving.", "Study of classes, objects, inheritance, and polymorphism.",
            "Implementation and analysis of common data structures.", "Design and analysis of efficient algorithms.",
            "Relational databases, SQL, normalization, and transactions.", "Processes, threads, memory management, and file systems.",
            "Network protocols, routing, and internet architecture.", "Software development lifecycle and engineering practices.",
            "Frontend and backend web application development.", "Development of applications for mobile devices.",
            "Principles of information security and threat protection.", "Introduction to intelligent systems and AI techniques.",
            "Supervised and unsupervised learning algorithms.", "Cloud services, deployment models, and virtualization.",
            "Design of scalable distributed applications.", "CPU organization, memory hierarchy, and instruction sets.",
            "Logic, sets, graphs, and combinatorics.", "Matrices, vectors, and linear transformations.",
            "Limits, derivatives, integrals, and applications.", "Probability theory and statistical analysis.",
            "Fundamental principles of mechanics and electromagnetism.", "Basic concepts of chemical reactions and materials.",
            "Principles of microeconomics and macroeconomics.", "Planning, execution, and management of software projects.",
            "Design of user-friendly software interfaces.", "Continuous integration, deployment, and automation practices.",
            "Processing and analysis of large-scale datasets.", "Rendering, modeling, and visualization techniques.",
            "Programming and design of embedded hardware systems.", "Lexical analysis, parsing, and code generation."
    };

    public List<CourseEntity> generate() {
        log.debug("generate courses");
        return IntStream.range(0, courseNames.length).mapToObj(i ->
                new CourseEntity(courseNames[i], courseDescriptions[i])).toList();
    }
}
