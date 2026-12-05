<!DOCTYPE html>
<html lang="en">
<head>
    <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>StudyTrack — Test Your Knowledge. Achieve Your Goals.</title>
   <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<a class="skip-link" href="#main-content">Skip to main content</a>
<header>
    <a class="logo" href="#top" aria-label="StudyTrack home">
        <span class="logo-badge" aria-hidden="true">🎓</span>
        StudyTrack
    </a>


<nav class="primary-nav" aria-label="Primary">
    <ul>
        <li><a href="#" onclick="showSection('features-section'); return false;">Features</a></li>
        <li><a href="#" onclick="showSection('how-it-works-section'); return false;">How It Works</a></li>
        <li><a href="#" onclick="showSection('pricing-section'); return false;">Pricing</a></li>
        <li><a href="#" onclick="showSection('about-section'); return false;">About</a></li>
    </ul>
</nav>

    <div class="header-actions">
        <a class="link-btn" href="${pageContext.request.contextPath}/login">Login</a>
        <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-lg">Get Started Free</a>
    </div>
</header>

<main id="main-content">
    <section class="hero" id="top" aria-labelledby="hero-heading">
        <div class="hero-copy">
            <h1 id="hero-heading">
                Track Your Study.<br>
                <span class="accent">Achieve</span> Your Goals.
            </h1>
            <p>Attempt quizzes, track your scores, build good study habits, and achieve your goals with StudyTrack.</p>
            <div class="hero-ctas">
               <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-lg">Get Started Free</a>
                <button type="button" class="watch-demo" aria-label="Watch a demo video of StudyTrack">
                    <span class="play-circle" aria-hidden="true">▶</span>
                    Watch Demo
                </button>
            </div>
            <div class="trusted">
                <div class="avatars" aria-hidden="true">
                    <span style="background:#f59e0b;">A</span>
                    <span style="background:#4f46e5;">B</span>
                    <span style="background:#22c55e;">C</span>
                    <span style="background:#ec4899;">D</span>
                </div>
                <p>Trusted by <strong>10,000+</strong> students</p>
            </div>
        </div>

        <div class="hero-art" aria-hidden="true">
            <div class="art-blob"></div>
            <figure>
                <svg class="person" viewBox="0 0 200 260" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Illustration of a student sitting cross-legged using a laptop">
                    <ellipse cx="100" cy="245" rx="70" ry="10" fill="#e6e3fb"/>
                    <rect x="55" y="60" width="90" height="110" rx="30" fill="#4f46e5"/>
                    <circle cx="100" cy="45" r="30" fill="#2b2b40"/>
                    <circle cx="100" cy="50" r="24" fill="#f2c9a0"/>
                    <rect x="70" y="150" width="60" height="55" rx="18" fill="#2b2b40"/>
                    <rect x="72" y="175" width="56" height="34" rx="8" fill="#dcdcec" transform="rotate(-3 100 190)"/>
                    <rect x="80" y="182" width="40" height="22" rx="3" fill="#8b8ba0"/>
                </svg>
            </figure>
            <div class="floating-card fc-1">
                <span class="check-dot">✓</span>
                Task Completed
            </div>
            <div class="floating-card fc-2">
                📈 Progress +24%
            </div>
        </div>
    </section>

    <section class="feature-strip" aria-label="Key features">
        <article class="feature-card">
            <div class="feature-icon">📝</div>
            <h3>Online Quizzes</h3>
            <p>Take quizzes anytime from any device.</p>
        </article>

        <article class="feature-card">
            <div class="feature-icon">⚡</div>
            <h3>Instant Results</h3>
            <p>Get your score immediately after submission.</p>
        </article>

        <article class="feature-card">
            <div class="feature-icon">📊</div>
            <h3>Performance Tracking</h3>
            <p>Analyze your strengths and weaknesses.</p>
        </article>

        <article class="feature-card">
            <div class="feature-icon">🏆</div>
            <h3>Leaderboard</h3>
            <p>Compete and improve your ranking.</p>
        </article>
    </section>

    <!-- Features Details -->
    <section id="features-section" class="info-section redesigned-section" style="display:none;">
        <div class="section-heading">
            <span class="eyebrow">LEARN SMARTER</span>
            <h2>Everything you need to make progress</h2>
            <p>StudyTrack brings practice, feedback and progress insights together in one simple place. Spend less time figuring out what to do next and more time learning.</p>
        </div>
        <div class="feature-grid">
            <article class="feature-card">
                <div class="feature-icon">📝</div>
                <h3>Online Quiz System</h3>
                <p>Practice from wherever you are. Choose available quizzes, answer multiple-choice questions and submit your attempt when you are ready.</p>
                <span class="card-note">Practice on your schedule</span>
            </article>
            <article class="feature-card">
                <div class="feature-icon">📊</div>
                <h3>Detailed Performance Analytics</h3>
                <p>Review your scores and accuracy after each attempt. Use the results to spot topics you understand well and areas that deserve another look.</p>
                <span class="card-note">Turn results into next steps</span>
            </article>
            <article class="feature-card">
                <div class="feature-icon">⏱️</div>
                <h3>Timed Tests</h3>
                <p>Build confidence under exam-style conditions with countdown timers. Timed attempts help you practise pacing and make every minute count.</p>
                <span class="card-note">Build exam-day confidence</span>
            </article>
            <article class="feature-card">
                <div class="feature-icon">⚡</div>
                <h3>Instant Results</h3>
                <p>Get your score as soon as your quiz is evaluated. Quick feedback makes it easier to understand how you performed and decide what to revise.</p>
                <span class="card-note">Feedback without the wait</span>
            </article>
            <article class="feature-card">
                <div class="feature-icon">🏆</div>
                <h3>Leaderboard & Motivation</h3>
                <p>See how your results compare with other learners. Friendly competition can add motivation while keeping your focus on steady improvement.</p>
                <span class="card-note">Celebrate your progress</span>
            </article>
            <article class="feature-card">
                <div class="feature-icon">📱</div>
                <h3>Learn Anywhere</h3>
                <p>Access the platform from a device with an internet connection. Fit short practice sessions into your day, whether you are at home or on the move.</p>
                <span class="card-note">Flexible learning, wherever you are</span>
            </article>
        </div>
        <div class="section-callout">
            <div><strong>Small sessions. Consistent progress.</strong><p>Make practice a regular part of your routine and use every result as a guide for what to learn next.</p></div>
            <a href="${pageContext.request.contextPath}/register" class="btn btn-primary">Start Practising</a>
        </div>
    </section>

    <!-- How It Works -->
    <section id="how-it-works-section" class="info-section redesigned-section" style="display:none;">
        <div class="section-heading">
            <span class="eyebrow">YOUR LEARNING JOURNEY</span>
            <h2>From sign-up to stronger results</h2>
            <p>Getting started is straightforward. Follow four simple steps to practise, check your understanding and keep improving.</p>
        </div>
        <div class="steps-grid">
            <article class="step-card"><span class="step-number">01</span><div class="feature-icon">👤</div><h3>Create Your Account</h3><p>Register with your details and log in to open your StudyTrack learning space. Your account gives you a place to begin and review your activity.</p></article>
            <article class="step-card"><span class="step-number">02</span><div class="feature-icon">📚</div><h3>Choose a Quiz</h3><p>Browse the available quizzes and select a subject or topic you want to work on. Pick a practice session that matches your current learning goal.</p></article>
            <article class="step-card"><span class="step-number">03</span><div class="feature-icon">✍️</div><h3>Answer & Submit</h3><p>Read each question carefully and select your answers. If the quiz is timed, keep an eye on the countdown and submit your attempt before time runs out.</p></article>
            <article class="step-card"><span class="step-number">04</span><div class="feature-icon">📈</div><h3>Review & Improve</h3><p>Check your score and performance insights after submission. Identify topics to revisit, practise again and use each attempt to build confidence.</p></article>
        </div>
        <div class="how-it-works-note"><span class="note-icon">💡</span><div><strong>Make every attempt count</strong><p>Don't stop at your score. Review your performance, revisit challenging concepts and try another quiz to measure your progress over time.</p></div></div>
        <div class="center-action"><a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-lg">Create Your Free Account</a></div>
    </section>

    <!-- Pricing -->
    <section id="pricing-section" class="info-section redesigned-section" style="display:none;">
        <div class="section-heading">
            <span class="eyebrow">SIMPLE, STUDENT-FRIENDLY PRICING</span>
            <h2>Everything you need. Nothing to pay.</h2>
            <p>StudyTrack is designed to make learning and self-assessment accessible. Get started without a subscription or payment details.</p>
        </div>
        <div class="pricing-wrap">
            <article class="pricing-card">
                <div class="pricing-top"><span class="pricing-label">STUDYTRACK ACCESS</span><span class="pricing-icon">🎓</span></div>
                <h3>Free Plan</h3>
                <div class="price">₹0 <span>/ forever</span></div>
                <p class="pricing-description">A simple way to practise, assess your knowledge and follow your learning progress.</p>
                <a href="${pageContext.request.contextPath}/register" class="btn btn-primary pricing-button">Get Started Free</a>
                <div class="included-title">What's included</div>
                <ul class="included-list">
                    <li>✓ Create an account and access the platform</li>
                    <li>✓ Attempt available online quizzes</li>
                    <li>✓ Get results after quiz submission</li>
                    <li>✓ Review scores and performance insights</li>
                    <li>✓ Practise at your own pace</li>
                    <li>✓ No subscription or hidden platform fees</li>
                </ul>
            </article>
            <aside class="pricing-aside">
                <div class="aside-icon">✨</div>
                <h3>Learning should be accessible to everyone.</h3>
                <p>There are no paid tiers or premium upgrades described for StudyTrack. The core experience is available free, so you can focus on learning rather than managing a subscription.</p>
                <div class="pricing-points"><div><strong>₹0</strong><span>Platform access</span></div><div><strong>0</strong><span>Subscription plans</span></div><div><strong>100%</strong><span>Focus on learning</span></div></div>
                <small>Quiz availability and specific features may depend on what is provided on the platform.</small>
            </aside>
        </div>
        <div class="pricing-faq">
            <h3>Frequently asked questions</h3>
            <details><summary>Do I need to pay to create an account?</summary><p>No. Creating a StudyTrack account and using the platform is free.</p></details>
            <details><summary>Is there a monthly or yearly subscription?</summary><p>No subscription plan or recurring platform fee is required.</p></details>
            <details><summary>Can I practise more than once?</summary><p>You can practise at your own pace using the quizzes available on the platform. Availability may vary by quiz.</p></details>
        </div>
    </section>

    <!-- About -->
    <section id="about-section" class="info-section" style="display:none;">
        <h2>About StudyTrack</h2>

        <div class="feature-strip">

            <article class="feature-card">
                <div class="feature-icon">🎓</div>
                <h3>Our Mission</h3>
                <p>
                    StudyTrack was created to make online learning and assessment
                    simple, engaging and effective for students of all levels.
                </p>
            </article>

            <article class="feature-card">
                <div class="feature-icon">📝</div>
                <h3>Online Quiz Platform</h3>
                <p>
                    Our platform allows students to participate in quizzes,
                    test their knowledge and receive instant feedback
                    on their performance.
                </p>
            </article>

            <article class="feature-card">
                <div class="feature-icon">📈</div>
                <h3>Track Progress</h3>
                <p>
                    With detailed analytics and performance reports,
                    students can easily identify strengths and areas
                    for improvement.
                </p>
            </article>

            <article class="feature-card">
                <div class="feature-icon">🌍</div>
                <h3>Accessible Anywhere</h3>
                <p>
                    StudyTrack can be accessed from any device with an
                    internet connection, making learning flexible and convenient.
                </p>
            </article>

        </div>

        <div style="text-align:center; margin-top:30px;">
            <h3>Why Choose StudyTrack?</h3>
            <p style="max-width:800px; margin:auto;">
                StudyTrack combines simplicity, speed and powerful analytics
                to create a seamless online quiz experience. Whether you are
                preparing for exams, practicing concepts or assessing your
                understanding, StudyTrack helps you stay motivated and achieve
                your learning goals.
            </p>
        </div>
    </section>

</main>

<footer class="site-footer">
    <a href="#">© 2026 StudyTrack. All rights reserved.</a>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>