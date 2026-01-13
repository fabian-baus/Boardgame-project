import { Link } from "react-router-dom";
import { Form, Button } from "react-bootstrap";
import {COLORS} from "../static/StaticResources";

function StyledFormInput({ handleChange, value, placeholder, label, name }) {

    const inputType = name.toLowerCase().includes("password") ? "password" : "text";
    return (
        <Form.Group className="mb-4">
            <Form.Label style={{ 
                color: COLORS.emerald, 
                fontWeight: '500',
                fontFamily: 'var(--font-body)'
            }}>{label}</Form.Label>
            <Form.Control
                type={inputType}
                onChange={handleChange}
                name={name}
                id={name}
                value={value || ""}
                placeholder={placeholder}
                style={{
                    backgroundColor: COLORS.cardBackground,
                    borderColor: COLORS.emerald,
                    color: COLORS.lightGrayText,
                    borderWidth: '2px',
                    fontFamily: 'var(--font-body)'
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
                        color: COLORS.appBackground,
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
