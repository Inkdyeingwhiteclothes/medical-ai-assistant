ALTER TABLE `prompt_config`
  ADD COLUMN `few_shot_examples` LONGTEXT NULL COMMENT 'few-shot 示例消息(JSON数组)' AFTER `medical_disclaimer`;

UPDATE `prompt_config`
SET `few_shot_examples` = '[]'
WHERE `few_shot_examples` IS NULL;
