import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TypemasterFormComponent } from './typemaster-form.component';

describe('TypemasterFormComponent', () => {
  let component: TypemasterFormComponent;
  let fixture: ComponentFixture<TypemasterFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ TypemasterFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TypemasterFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
