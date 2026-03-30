-- Jobase Seed Data
-- Note: embeddings are placeholder zeros for now.
-- Real embeddings will be generated via Ollama at runtime.

INSERT INTO companies (name, website, metadata) VALUES
    ('Trendyol',    'https://trendyol.com',    '{"size": "large",  "industry": "e-commerce"}'),
    ('Getir',       'https://getir.com',        '{"size": "large",  "industry": "delivery"}'),
    ('Insider',     'https://useinsider.com',   '{"size": "medium", "industry": "saas"}'),
    ('Figopara',    'https://figopara.com',     '{"size": "small",  "industry": "fintech"}'),
    ('Colendi',     'https://colendi.com',      '{"size": "medium", "industry": "fintech"}');

INSERT INTO jobs (company_id, title, description, location, job_type, salary_min, salary_max, tags, requirements, embedding) VALUES
(
    1,
    'Backend Developer',
    'We are looking for a backend developer with experience in Java and Spring Boot. You will design and maintain high-performance APIs serving millions of users.',
    'Istanbul',
    'hybrid',
    80000, 120000,
    ARRAY['java', 'spring-boot', 'postgresql', 'docker'],
    '{"experience_years": 2, "degree": "required", "languages": ["Java", "SQL"]}',
    array_fill(0, ARRAY[768])::vector
),
(
    1,
    'Frontend Developer',
    'Join our frontend team to build responsive and accessible user interfaces using React and TypeScript.',
    'Istanbul',
    'hybrid',
    70000, 110000,
    ARRAY['react', 'typescript', 'css', 'git'],
    '{"experience_years": 2, "degree": "preferred", "languages": ["TypeScript", "JavaScript"]}',
    array_fill(0, ARRAY[768])::vector
),
(
    2,
    'Full Stack Developer',
    'Build and scale features across the full stack. We use Node.js on the backend and React on the frontend.',
    'Istanbul',
    'onsite',
    90000, 130000,
    ARRAY['nodejs', 'react', 'mongodb', 'redis'],
    '{"experience_years": 3, "degree": "preferred", "languages": ["JavaScript", "TypeScript"]}',
    array_fill(0, ARRAY[768])::vector
),
(
    3,
    'DevOps Engineer',
    'Manage our cloud infrastructure on AWS. Experience with Kubernetes, Docker, and CI/CD pipelines required.',
    'Remote',
    'remote',
    100000, 150000,
    ARRAY['docker', 'kubernetes', 'aws', 'ci-cd', 'terraform'],
    '{"experience_years": 3, "degree": "required", "languages": ["Bash", "Python"]}',
    array_fill(0, ARRAY[768])::vector
),
(
    3,
    'Data Engineer',
    'Design and maintain data pipelines. Work with large datasets using Python, Spark, and PostgreSQL.',
    'Remote',
    'remote',
    95000, 140000,
    ARRAY['python', 'postgresql', 'spark', 'airflow'],
    '{"experience_years": 3, "degree": "required", "languages": ["Python", "SQL"]}',
    array_fill(0, ARRAY[768])::vector
),
(
    4,
    'RPA Developer',
    'Develop and maintain robotic process automation workflows. Experience with UiPath or Robomotion preferred.',
    'Istanbul',
    'hybrid',
    60000, 90000,
    ARRAY['rpa', 'uipath', 'robomotion', 'automation', 'csharp'],
    '{"experience_years": 1, "degree": "preferred", "languages": ["C#", "VBA"]}',
    array_fill(0, ARRAY[768])::vector
),
(
    5,
    'Backend Developer',
    'Work on our core banking platform using .NET Core and MSSQL. Build secure and compliant financial APIs.',
    'Istanbul',
    'onsite',
    85000, 125000,
    ARRAY['dotnet', 'csharp', 'mssql', 'rest-api'],
    '{"experience_years": 2, "degree": "required", "languages": ["C#", "SQL"]}',
    array_fill(0, ARRAY[768])::vector
),
(
    5,
    'AI Integration Engineer',
    'Integrate large language models into our products. Experience with embeddings, vector databases, and RAG pipelines.',
    'Remote',
    'remote',
    110000, 160000,
    ARRAY['python', 'pgvector', 'langchain', 'ollama', 'postgresql'],
    '{"experience_years": 2, "degree": "preferred", "languages": ["Python", "SQL"]}',
    array_fill(0, ARRAY[768])::vector
);