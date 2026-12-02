ALTER TABLE recording_management.recording_session
    ADD CONSTRAINT recording_session_call_session_id_key UNIQUE (call_session_id);
