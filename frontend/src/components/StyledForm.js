import { Link } from "react-router-dom";
import { Form, Button } from "react-bootstrap";

const COLORS = {
    appBackground: '#1a1d29',
    cardBackground: '#2d3748',
    emerald: '#10b981',
    lightGrayText: '#d1d5db',
    iconBackground: '#4a5568',
};
function StyledFormInput({ handleChange, value, placeholder, label, name }) {
    const COLOR = {
        appBackground: '#1a1d29',
        cardBackground: '#2d3748',
        emerald: '#10b981',
        lightGrayText: '#d1d5db',
        iconBackground: '#4a5568',
    };

    const inputType = name.toLowerCase().includes("password") ? "password" : "text";
    return (
        <Form.Group className="mb-4">
            <Form.Label style={{ color: COLOR.emerald, fontWeight: '500' }}>{label}</Form.Label>
            <Form.Control
                type={inputType}
                onChange={handleChange}
                name={name}
                id={name}
                value={value || ""}
                placeholder={placeholder}
                style={{
                    backgroundColor: COLOR.cardBackground,
                    borderColor: COLOR.emerald,
                    color: COLOR.lightGrayText,
                    borderWidth: '2px'
                }}
                className="light-gray-placeholder"
            />
        </Form.Group>
    );
}

export function StyledForm({ handleSubmit, handleChange, inputs, values, successName, cancelLink }) {
    if (!inputs) return null;

    return (
        <Form onSubmit={handleSubmit}>
            {inputs.map((input) => (
                <StyledFormInput
                    key={input.name}
                    handleChange={handleChange}
                    value={values[input.name]}
                    placeholder={input.placeholder}
                    label={input.label}
                    name={input.name}
                />
            ))}
            <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center' }}>
                <Button
                    type="submit"
                    style={{
                        backgroundColor: COLORS.emerald,
                        borderColor: COLORS.emerald,
                        padding: '0.5rem 2rem',
                        fontWeight: '500'
                    }}
                >
                    {successName}
                </Button>
                <Link to={cancelLink} style={{ textDecoration: 'none' }}>
                    <Button
                        variant="secondary"
                        style={{
                            backgroundColor: COLORS.iconBackground,
                            borderColor: COLORS.emerald,
                            color: COLORS.lightGrayText,
                            padding: '0.5rem 2rem',
                            fontWeight: '500',
                            borderWidth: '2px'
                        }}
                    >
                        Cancel
                    </Button>
                </Link>
            </div>
        </Form>
    );
}
