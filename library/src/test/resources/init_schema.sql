CREATE SCHEMA "CON_LOG" AUTHORIZATION "APL_4PL";

CREATE TABLE "CON_LOG".param(
    key varchar(50) primary key not null, 
    value text null,
    log jsonb null,
    last_update timestamp default current_timestamp
);

-- DROP PROCEDURE "CENTRO_4PL"."getCenterAll"(in text, inout refcursor);

CREATE OR REPLACE PROCEDURE "CON_LOG".param_get_all(INOUT res refcursor)
 LANGUAGE plpgsql
AS $procedure$
BEGIN
    OPEN res FOR
    SELECT * FROM"CON_LOG".param;
  END;

$procedure$
;

CREATE OR REPLACE PROCEDURE "CON_LOG".param_create(in v_key text, in v_value text, INOUT res int)
 LANGUAGE plpgsql
AS $procedure$
DECLARE
    v_log jsonb;
    v_current_value text;
BEGIN

    select value, case when "log" is null then '{"prevValues":[]}'::jsonb else "log" end into v_current_value, v_log from "CON_LOG".param where "key" = v_key;
    
    INSERT INTO "CON_LOG".param ("key",value) VALUES (v_key,v_value)
    on conflict ("key") do update 
    set value = v_value, "log" = jsonb_set(v_log, '{prevValues}', (v_log->'prevValues') || to_jsonb(v_current_value));
    res:=1;
END;

$procedure$
;

CREATE OR REPLACE PROCEDURE "CON_LOG".param_delete(in v_key text, INOUT res int)
 LANGUAGE plpgsql
AS $procedure$
DECLARE
    v_log jsonb;
    v_current_value text;
BEGIN
    
    DELETE FROM "CON_LOG".param WHERE "key" = v_key;
    res:=1;
END;

$procedure$
;

-- DROP FUNCTION "UTIL_4PL".notifyparams();

CREATE OR REPLACE FUNCTION "CON_LOG".params_notify_db_change()
 RETURNS trigger
 LANGUAGE plpgsql
AS $function$
    begin

    EXECUTE pg_notify('params', '"CREATE"<-->"' || coalesce( new."key", old."key", 'sk') || '"<-->"' || coalesce(new."value", 'sv') || '"');
    return coalesce(new, old);
END;
$function$
;

CREATE OR REPLACE FUNCTION "CON_LOG".params_notify_db_delete()
 RETURNS trigger
 LANGUAGE plpgsql
AS $function$
    begin

    EXECUTE pg_notify('params', '"DELETE"<-->"' || coalesce( new."key", old."key", 'sk') || '"<-->"' || coalesce(new."value", 'sv') || '"');
    return coalesce(new, old);
END;
$function$
;

create trigger notify_params_change after 
    insert or update 
    on
    "CON_LOG".param for each row execute function "CON_LOG".params_notify_db_change();

create trigger notify_params_delete after 
    delete
    on
    "CON_LOG".param for each row execute function "CON_LOG".params_notify_db_delete();
