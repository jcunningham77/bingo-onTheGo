ALTER TABLE app_config
ADD COLUMN ads_enabled BOOLEAN NOT NULL DEFAULT false,
ADD COLUMN banner_ads_enabled BOOLEAN NOT NULL DEFAULT false,
ADD COLUMN mrec_ads_enabled BOOLEAN NOT NULL DEFAULT false,
ADD COLUMN mrec_screens TEXT[] NOT NULL DEFAULT '{}',
ADD COLUMN banner_ad_unit_id_android TEXT NOT NULL DEFAULT '',
ADD COLUMN banner_ad_unit_id_ios TEXT NOT NULL DEFAULT '',
ADD COLUMN mrec_ad_unit_id_android TEXT NOT NULL DEFAULT '',
ADD COLUMN mrec_ad_unit_id_ios TEXT NOT NULL DEFAULT '';
