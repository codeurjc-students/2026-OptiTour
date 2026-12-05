interface ErrorCardProps {
    text: string
}

import './error-card.css';

export default function ErrorCard({ text }: ErrorCardProps) {
    return (
        <div className="ot-error-card" role="alert">
            <svg
                className="ot-error-card__icon"
                width="20"
                height="20"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
            >
                <circle cx="12" cy="12" r="10" />
                <line x1="12" y1="8" x2="12" y2="12" />
                <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
            <span className="ot-error-card__text">{text}</span>
        </div>
    );
}
