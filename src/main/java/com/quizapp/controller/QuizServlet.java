package com.quizapp.controller;

import com.quizapp.model.Attempt;
import com.quizapp.model.Option;
import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.service.AttemptService;
import com.quizapp.service.OptionService;
import com.quizapp.service.QuestionService;
import com.quizapp.service.QuizService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@WebServlet("/quizzes")
public class QuizServlet extends HttpServlet {

    private QuizService quizService;
    private QuestionService questionService;
    private OptionService optionService;
    private AttemptService attemptService;

    @Override
    public void init() throws ServletException {
        quizService = new QuizService();
        questionService = new QuestionService();
        try {
            optionService = new OptionService();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        attemptService=new AttemptService();
    }

    // GET
    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)throws ServletException, IOException {
        String action = request.getParameter("action");

        // DEFAULT → LIST
        if (action == null || action.equals("list")) {
            showQuizList(request, response);
            return;
        }


        // VIEW QUIZ
        if (action.equals("view")) {
            viewQuiz(request, response);
            return;
        }

        // INTRODUCTION
        if (action.equals("take")) {
            takeQuiz(request, response);
            return;
        }
        // ACTUAL QUIZ
        if (action.equals("play")) {
            playQuiz(request, response);
            return;
        }

        // UNKNOWN ACTION
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    // SHOW ALL QUIZZES
    private void showQuizList(HttpServletRequest request,HttpServletResponse response)throws ServletException, IOException {
        List<Quiz> quizzes =quizService.getAllQuizzes();
        request.setAttribute("quizzes",quizzes);
        request.getRequestDispatcher("/WEB-INF/views/user/quizzes.jsp").forward(request,response);
    }
    // VIEW QUIZ DETAILS

    private void viewQuiz(HttpServletRequest request,HttpServletResponse response)throws ServletException, IOException {
        String quiz_id_parameter =request.getParameter("quiz_id");
        if (quiz_id_parameter == null || quiz_id_parameter.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath()+ "/quizzes?action=list");
            return;
        }
        try {
            int quiz_id =Integer.parseInt(quiz_id_parameter);
            Quiz quiz =quizService.getQuizById(quiz_id);
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,"Quiz not found");
                return;
            }
            request.setAttribute("quiz",quiz);
            request.getRequestDispatcher("/WEB-INF/views/user/take-quiz.jsp").forward(request,response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,"Invalid quiz_id");
        }
    }

    private void takeQuiz( HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String quiz_id_parameter = request.getParameter("quiz_id");
        if (quiz_id_parameter == null || quiz_id_parameter.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/quizzes?action=list" );
            return;
        }
        try {
            int quiz_id = Integer.parseInt(quiz_id_parameter);
            // GET QUIZ
            Quiz quiz = quizService.getQuizById(quiz_id);
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,"Quiz not found");
                return;
            }

            // GET QUESTIONS
            List<Question> questions = questionService.getQuestionsByQuizId(quiz_id);

            // SEND QUIZ
            request.setAttribute("quiz",quiz);

            // SEND QUESTIONS
            request.setAttribute("questions", questions);

            // GET ATTEMPT ID FROM SESSION
            jakarta.servlet.http.HttpSession session = request.getSession(false);
            if (session != null) {
                Object attemptId = session.getAttribute("attemptId");
                if (attemptId != null) {
                    request.setAttribute("attemptId", attemptId );
                }
            }

            // FORWARD TO QUIZ PAGE
            request.getRequestDispatcher("/WEB-INF/views/user/take-quiz.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,"Invalid quiz_id");
        }
    }

    private void playQuiz(HttpServletRequest request,HttpServletResponse response) throws ServletException, IOException {
        String quiz_id_parameter = request.getParameter("quiz_id");
        // CHECK QUIZ ID
        if (quiz_id_parameter == null || quiz_id_parameter.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/quizzes?action=list" );
            return;
        }
        try {
            int quiz_id = Integer.parseInt(quiz_id_parameter.trim());
            // GET QUIZ
            Quiz quiz = quizService.getQuizById(quiz_id);
            if (quiz == null) {
                response.sendError( HttpServletResponse.SC_NOT_FOUND,"Quiz not found");
                return;
            }
            // GET QUESTIONS (cached)
            List<Question> cachedQuestions = questionService.getQuestionsByQuizId(quiz_id);
            if (cachedQuestions == null || cachedQuestions.isEmpty()) {
                request.setAttribute("error", "This quiz does not have any questions yet.");
                request.setAttribute("quiz", quiz);
                request.getRequestDispatcher("/WEB-INF/views/user/take-quiz.jsp").forward(request, response);
                return;
            }

            // Load all options for the quiz in a single cached lookup (no N+1 queries)
            Map<Integer, List<Option>> optionsByQuestion = optionService.getOptionsGroupedByQuestionForQuiz(quiz_id);
            List<Question> questionsForView = new ArrayList<>(cachedQuestions.size());
            for (Question q : cachedQuestions) {
                Question copy = new Question();
                copy.setQuestion_id(q.getQuestion_id());
                copy.setQuiz_id(q.getQuiz_id());
                copy.setQuestion_text(q.getQuestion_text());
                copy.setOptions(optionsByQuestion.getOrDefault(q.getQuestion_id(), Collections.emptyList()));
                questionsForView.add(copy);
            }

            HttpSession session = request.getSession(false);
            Object attemptId = session != null ? session.getAttribute("attemptId_" + quiz_id) : null;
            if (attemptId == null && session != null) {
                attemptId = session.getAttribute("attemptId");
            }
            request.setAttribute("attemptId", attemptId);
            request.setAttribute("quiz", quiz);
            request.setAttribute("questions", questionsForView);

            request.getRequestDispatcher("/WEB-INF/views/user/quiz.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,"Invalid quiz_id");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("submit".equals(action)) {
            submitQuiz(request, response);
            return;
        }
        response.sendError( HttpServletResponse.SC_BAD_REQUEST,"Invalid quiz action");
    }
    private void submitQuiz(HttpServletRequest request,HttpServletResponse response) throws ServletException, IOException {
        String quiz_id_parameter = request.getParameter("quiz_id");
        if (quiz_id_parameter == null || quiz_id_parameter.trim().isEmpty()) {
            response.sendError( HttpServletResponse.SC_BAD_REQUEST,"quiz_id is required");
            return;
        }

        int quiz_id;
        try {
            quiz_id = Integer.parseInt( quiz_id_parameter.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,"Invalid quiz_id");
            return;
        }

        // GET LOGGED-IN USER
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        // GET ATTEMPT ID (supports multiple concurrent quizzes per user)
        int attemptId = -1;
        String attemptParam = request.getParameter("attempt_id");
        if (attemptParam != null && !attemptParam.trim().isEmpty()) {
            try {
                attemptId = Integer.parseInt(attemptParam.trim());
            } catch (NumberFormatException ignored) {
                attemptId = -1;
            }
        }
        if (attemptId <= 0) {
            Object attemptObject = session.getAttribute("attemptId_" + quiz_id);
            if (attemptObject == null) {
                attemptObject = session.getAttribute("attemptId");
            }
            if (attemptObject instanceof Integer) {
                attemptId = (Integer) attemptObject;
            }
        }
        if (attemptId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quiz attempt not found");
            return;
        }

        Attempt existingAttempt = attemptService.getAttemptById(attemptId);
        if (existingAttempt == null
                || existingAttempt.getUser_id() != userId
                || existingAttempt.getQuiz_id() != quiz_id
                || existingAttempt.getCompleted_at() != null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid or already submitted quiz attempt");
            return;
        }

        // GET QUESTIONS & OPTIONS (cached batch lookup, O(1) per question)
        List<Question> questions = questionService.getQuestionsByQuizId(quiz_id);
        if (questions == null || questions.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quiz has no questions");
            return;
        }
        Map<Integer, Option> optionsById = optionService.getOptionsMapByQuizId(quiz_id);

        // CALCULATE SCORE (verify selected option belongs to the current question)
        int correctAnswers = 0;
        for (Question question : questions) {
            String parameterName = "question_" + question.getQuestion_id();
            String selectedOption = request.getParameter(parameterName);
            if (selectedOption == null || selectedOption.trim().isEmpty()) {
                continue;
            }
            int selectedOptionId;
            try {
                selectedOptionId = Integer.parseInt(selectedOption.trim());
            } catch (NumberFormatException e) {
                continue;
            }

            Option selectedOptionObject = optionsById.get(selectedOptionId);
            if (selectedOptionObject != null
                    && selectedOptionObject.getQuestion_id() == question.getQuestion_id()
                    && selectedOptionObject.isIs_correct()) {
                correctAnswers++;
            }
        }
        int totalQuestions = questions.size();
        // SAVE RESULT
        Attempt attempt = new Attempt();
        attempt.setAttempt_id(attemptId);
        attempt.setUser_id(userId);
        attempt.setQuiz_id(quiz_id);
        attempt.setScore(correctAnswers);
        attempt.setTotal_questions(totalQuestions);

        boolean updated = attemptService.updateAttempt(attempt);
        if (!updated) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to save quiz result");
            return;
        }
        session.removeAttribute("attemptId_" + quiz_id);
        Object legacyAttemptId = session.getAttribute("attemptId");
        if (legacyAttemptId instanceof Integer && ((Integer) legacyAttemptId) == attemptId) {
            session.removeAttribute("attemptId");
        }

        // CALCULATE WRONG ANSWERS
        int wrongAnswers = totalQuestions - correctAnswers;

        // CALCULATE PERCENTAGE
        double percentage = 0;
        if (totalQuestions > 0) {
            percentage =((double) correctAnswers /totalQuestions) * 100;
        }

        // GET QUIZ FROM DATABASE
        Quiz quiz = quizService.getQuizById(quiz_id);
        if (quiz == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,"Quiz not found");
            return;
        }

        // SEND DATA TO JSP
        request.setAttribute("quiz",quiz);
        request.setAttribute("attempt",attempt);
        request.setAttribute("correctAnswers",correctAnswers);
        request.setAttribute("wrongAnswers",wrongAnswers);
        request.setAttribute("totalQuestions",totalQuestions);
        request.setAttribute("percentage",percentage);

        // FORWARD TO RESULT PAGE
        request.getRequestDispatcher("/WEB-INF/views/user/result.jsp").forward(request, response);
    }
}