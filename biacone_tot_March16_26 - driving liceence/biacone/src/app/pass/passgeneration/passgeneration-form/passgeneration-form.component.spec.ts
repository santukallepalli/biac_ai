import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassgenerationFormComponent } from './passgeneration-form.component';

describe('PassgenerationFormComponent', () => {
  let component: PassgenerationFormComponent;
  let fixture: ComponentFixture<PassgenerationFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassgenerationFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassgenerationFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
