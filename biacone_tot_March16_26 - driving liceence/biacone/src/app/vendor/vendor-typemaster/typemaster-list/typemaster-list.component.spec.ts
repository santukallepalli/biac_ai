import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TypemasterListComponent } from './typemaster-list.component';

describe('TypemasterListComponent', () => {
  let component: TypemasterListComponent;
  let fixture: ComponentFixture<TypemasterListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ TypemasterListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TypemasterListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
