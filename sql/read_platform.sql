-- Reading platform extension for RuoYi-Vue.
-- Import after sql/ry_20260417.sql and sql/quartz.sql.

drop table if exists read_checkin;
drop table if exists read_plan_task;
drop table if exists read_plan;
drop table if exists read_student;
drop table if exists read_article;

create table read_article (
  article_id       bigint(20)      not null auto_increment comment 'article id',
  title            varchar(100)    not null                comment 'title',
  subject          varchar(20)     not null                comment 'subject',
  grade_level      varchar(20)     default ''              comment 'grade',
  difficulty       varchar(20)     default ''              comment 'difficulty',
  article_type     varchar(50)     default ''              comment 'article type',
  estimate_minutes int(4)          default 5               comment 'estimated minutes',
  content          text            not null                comment 'content',
  word_list        text                                    comment 'word json',
  question_json    text                                    comment 'question json',
  demo_text        text                                    comment 'standard demo text',
  demo_audio_url   varchar(500)    default ''              comment 'standard demo audio url',
  speech_voice_uri varchar(200)    default ''              comment 'web speech voice uri',
  follow_enabled   char(1)         default '0'             comment '0 enabled 1 disabled',
  status           char(1)         default '0'             comment '0 normal 1 disabled',
  sort_order       int(4)          default 0               comment 'sort',
  create_by        varchar(64)     default ''              comment 'creator',
  create_time      datetime                                comment 'create time',
  update_by        varchar(64)     default ''              comment 'updater',
  update_time      datetime                                comment 'update time',
  remark           varchar(500)    default null            comment 'remark',
  primary key (article_id)
) engine=innodb auto_increment=1 comment='reading article';

create table read_student (
  student_id       bigint(20)      not null auto_increment comment 'student id',
  student_name     varchar(50)     not null                comment 'student name',
  grade_level      varchar(20)     not null                comment 'grade',
  class_name       varchar(100)    default ''              comment 'class',
  subject_tags     varchar(200)    default ''              comment 'subject tags',
  guardian_name    varchar(50)     default ''              comment 'guardian',
  guardian_phone   varchar(30)     default ''              comment 'phone',
  status           char(1)         default '0'             comment '0 normal 1 disabled',
  create_by        varchar(64)     default ''              comment 'creator',
  create_time      datetime                                comment 'create time',
  update_by        varchar(64)     default ''              comment 'updater',
  update_time      datetime                                comment 'update time',
  remark           varchar(500)    default null            comment 'remark',
  primary key (student_id),
  key idx_read_student_grade (grade_level),
  key idx_read_student_class (class_name)
) engine=innodb auto_increment=1 comment='reading student';

create table read_plan (
  plan_id          bigint(20)      not null auto_increment comment 'plan id',
  plan_name        varchar(100)    not null                comment 'plan name',
  grade_level      varchar(20)     not null                comment 'grade',
  subject          varchar(20)     not null                comment 'subject',
  start_date       date                                    comment 'start date',
  end_date         date                                    comment 'end date',
  due_type         varchar(20)     default 'today'         comment 'today week custom',
  requirement      varchar(1000)   default ''              comment 'requirement',
  student_scope    varchar(500)    default ''              comment 'student scope',
  status           char(1)         default '0'             comment '0 enabled 1 disabled',
  create_by        varchar(64)     default ''              comment 'creator',
  create_time      datetime                                comment 'create time',
  update_by        varchar(64)     default ''              comment 'updater',
  update_time      datetime                                comment 'update time',
  remark           varchar(500)    default null            comment 'remark',
  primary key (plan_id),
  key idx_read_plan_grade_subject (grade_level, subject)
) engine=innodb auto_increment=1 comment='reading plan';

create table read_plan_task (
  task_id          bigint(20)      not null auto_increment comment 'task id',
  plan_id          bigint(20)      not null                comment 'plan id',
  article_id       bigint(20)      not null                comment 'article id',
  task_title       varchar(100)    not null                comment 'task title',
  requirement      varchar(1000)   default ''              comment 'task requirement',
  due_type         varchar(20)     default 'today'         comment 'today week custom',
  due_date         date                                    comment 'due date',
  follow_required  char(1)         default '0'             comment '0 enabled 1 disabled',
  sort_order       int(4)          default 0               comment 'sort',
  create_time      datetime                                comment 'create time',
  update_time      datetime                                comment 'update time',
  primary key (task_id),
  key idx_read_task_plan (plan_id),
  key idx_read_task_article (article_id)
) engine=innodb auto_increment=1 comment='reading plan task';

create table read_checkin (
  checkin_id        bigint(20)      not null auto_increment comment 'checkin id',
  plan_id           bigint(20)      default null            comment 'plan id',
  task_id           bigint(20)      default null            comment 'task id',
  student_id        bigint(20)      default null            comment 'student id',
  student_name      varchar(50)     default ''              comment 'student name',
  grade_level       varchar(20)     default ''              comment 'grade',
  class_name        varchar(100)    default ''              comment 'class',
  article_id        bigint(20)      default null            comment 'article id',
  subject           varchar(20)     default ''              comment 'subject',
  checkin_date      date            not null                comment 'checkin date',
  completion_status varchar(20)     default 'done'          comment 'todo done late',
  read_mode         varchar(20)     default 'silent'        comment 'silent follow listen',
  duration_seconds  int(10)         default 0               comment 'duration seconds',
  correct_count     int(4)          default 0               comment 'correct count',
  total_count       int(4)          default 0               comment 'total count',
  points_earned     int(8)          default 0               comment 'points',
  audio_url         varchar(500)    default ''              comment 'student audio url',
  create_time       datetime                                comment 'create time',
  primary key (checkin_id),
  key idx_read_checkin_date (checkin_date),
  key idx_read_checkin_student (student_id),
  key idx_read_checkin_task (task_id),
  key idx_read_checkin_article (article_id)
) engine=innodb auto_increment=1 comment='reading checkin';

insert into read_article values
(1, '春天的小路', 'chinese', '三年级', '基础', '课文朗读', 5,
'春天来了，学校旁边的小路变得热闹起来。柳树抽出了嫩绿的枝条，小草从泥土里探出头。几只小鸟停在树枝上唱歌，像是在欢迎每一个上学的孩子。',
'[{"word":"嫩绿","meaning":"浅而鲜亮的绿色"},{"word":"探出头","meaning":"慢慢露出来"}]',
'[{"text":"短文写的是哪个季节？","options":["春天","夏天","秋天"],"answer":0}]',
'朗读时语速放慢，在“春天来了”后稍作停顿，读出轻快的感觉。',
'',
'',
'0', '0', 1, 'admin', sysdate(), '', null, '语文示例'),
(2, 'A Picnic Day', 'english', '三年级', '基础', '生活故事', 4,
'It is sunny today. Lily and Tom go to the park with their parents. They sit under a big tree and have a picnic. After lunch, they fly a kite on the grass.',
'[{"word":"sunny","meaning":"晴朗的"},{"word":"picnic","meaning":"野餐"}]',
'[{"text":"Where do Lily and Tom go?","options":["The park","The zoo","The library"],"answer":0}]',
'Read clearly. Pause after each sentence and stress sunny, park, picnic.',
'',
'',
'0', '0', 2, 'admin', sysdate(), '', null, '英语示例');

insert into read_student values
(1, '安安', '三年级', '三年级一班', '语文,英语', '安安妈妈', '13800000001', '0', 'admin', sysdate(), '', null, ''),
(2, '林小可', '三年级', '三年级一班', '语文,科学', '林小可爸爸', '13800000002', '0', 'admin', sysdate(), '', null, '');

insert into read_plan values
(1, '三年级语文晨读计划', '三年级', 'chinese', curdate(), date_add(curdate(), interval 7 day), 'today', '每天完成一篇短文朗读，跟读后上传自己的阅读音频。', '三年级一班', '0', 'admin', sysdate(), '', null, ''),
(2, '三年级英语本周阅读', '三年级', 'english', curdate(), date_add(curdate(), interval 7 day), 'week', '本周完成英语短文阅读，至少上传一次跟读音频。', '三年级一班', '0', 'admin', sysdate(), '', null, '');

insert into read_plan_task values
(1, 1, 1, '朗读《春天的小路》', '当天必须完成朗读，并上传跟读音频。', 'today', curdate(), '0', 1, sysdate(), null),
(2, 2, 2, '跟读 A Picnic Day', '本周完成阅读和题目，建议使用跟读模式。', 'week', date_add(curdate(), interval 7 day), '0', 1, sysdate(), null);

insert into read_checkin values
(1, 1, 1, 1, '安安', '三年级', '三年级一班', 1, 'chinese', curdate(), 'done', 'follow', 245, 1, 1, 15, '', sysdate()),
(2, 2, 2, 2, '林小可', '三年级', '三年级一班', 2, 'english', curdate(), 'done', 'silent', 318, 1, 1, 15, '', sysdate());

-- Menu.
delete from sys_menu where menu_id between 3000 and 3069;
insert into sys_menu values('3000', '阅读平台', '0', '5', 'reading', null, '', '', 1, 0, 'M', '0', '0', '', 'education', 'admin', sysdate(), '', null, '阅读平台目录');
insert into sys_menu values('3001', '阅读看板', '3000', '1', 'dashboard', 'reading/dashboard/index', '', '', 1, 0, 'C', '0', '0', 'reading:dashboard:view', 'dashboard', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3002', '学生管理', '3000', '2', 'student', 'reading/student/index', '', '', 1, 0, 'C', '0', '0', 'reading:student:list', 'peoples', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3003', '文章管理', '3000', '3', 'article', 'reading/article/index', '', '', 1, 0, 'C', '0', '0', 'reading:article:list', 'documentation', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3004', '阅读计划', '3000', '4', 'plan', 'reading/plan/index', '', '', 1, 0, 'C', '0', '0', 'reading:plan:list', 'date-range', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3005', '阅读任务', '3000', '5', 'task', 'reading/task/index', '', '', 1, 0, 'C', '0', '0', 'reading:task:list', 'tickets', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3006', '阅读工作台', '3000', '6', 'workspace', 'reading/workspace/index', '', '', 1, 0, 'C', '0', '0', 'reading:workspace:view', 'reading', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3007', '打卡记录', '3000', '7', 'checkin', 'reading/checkin/index', '', '', 1, 0, 'C', '0', '0', 'reading:checkin:list', 'date', 'admin', sysdate(), '', null, '');

insert into sys_menu values('3010', '学生查询', '3002', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:student:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3011', '学生新增', '3002', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:student:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3012', '学生修改', '3002', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:student:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3013', '学生删除', '3002', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:student:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3014', '学生导出', '3002', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:student:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values('3020', '文章查询', '3003', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:article:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3021', '文章新增', '3003', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:article:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3022', '文章修改', '3003', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:article:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3023', '文章删除', '3003', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:article:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3024', '文章导出', '3003', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:article:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values('3030', '计划查询', '3004', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:plan:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3031', '计划新增', '3004', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:plan:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3032', '计划修改', '3004', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:plan:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3033', '计划删除', '3004', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:plan:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3034', '计划导出', '3004', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:plan:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values('3040', '任务查询', '3005', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:task:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3041', '任务新增', '3005', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:task:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3042', '任务修改', '3005', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:task:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3043', '任务删除', '3005', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:task:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3044', '任务导出', '3005', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:task:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values('3050', '打卡查询', '3007', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:checkin:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3051', '打卡新增', '3007', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:checkin:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3052', '打卡修改', '3007', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:checkin:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3053', '打卡删除', '3007', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:checkin:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3054', '打卡导出', '3007', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'reading:checkin:export', '#', 'admin', sysdate(), '', null, '');
