package com.example.resumeanalyzer.exception;

public class UnsupportedResumeFormatException extends ResumeProcessingException
{
    public UnsupportedResumeFormatException(String message)
    {
        super(message);
    }
}

